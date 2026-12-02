"""Audit des caméras avant un pilote (routine A de founder/ops.md) : une capture par caméra, un verdict.

    python -m restovision_edge.audit captures/salle-1.jpg captures/salle-2.jpg
    python -m restovision_edge.audit --camera rtsp://utilisateur:motdepasse@192.168.1.20/stream1
    python -m restovision_edge.audit captures/*.jpg --no-detect      # sans modèle : lumière et netteté seulement

Pour chaque image : luminosité (trop sombre, contre-jour), netteté, et, avec le modèle de détection, les tables
vues (combien, entières ou coupées par le bord, angle trop rasant, tables qui se masquent). Verdict :
« OK », « OK avec réserves » (liste) ou « Non adapté ». Pas de pilote sur une caméra « Non adapté ».

Les images ne sont ni enregistrées ni envoyées : l'audit tourne sur le poste ou le boîtier, et seul le texte
du rapport en sort.
"""
from __future__ import annotations

import argparse
import json
from dataclasses import asdict, dataclass, field
from pathlib import Path

OK, RESERVE, BLOCKING = "OK", "OK avec réserves", "Non adapté"

# Seuils de départ, à ajuster avec les premiers audits réels.
TOO_DARK = 45            # luminosité moyenne (0-255) sous laquelle la salle est trop sombre
DARK = 70
BURNT_SHARE = 0.12       # part de pixels saturés au-delà de laquelle il y a contre-jour ou surexposition
BURNT_LEVEL = 245
FLAT_CONTRAST = 25       # écart-type des niveaux de gris : en dessous, image terne (brouillard, vitre sale)
BLURRY = 60.0            # variance du laplacien sur l'image ramenée à 1280 px de large
VERY_BLURRY = 20.0
FLAT_TABLE = 0.28        # hauteur / largeur d'une table vue : en dessous, l'angle est trop rasant
EDGE_MARGIN = 0.01       # une table à moins de 1 % du bord est coupée par le cadre
OVERLAP = 0.3            # deux tables qui se recouvrent à plus de 30 % se masquent


@dataclass
class Finding:
    level: str      # RESERVE ou BLOCKING
    message: str


@dataclass
class CameraAudit:
    name: str
    verdict: str
    tables: int | None
    findings: list[Finding] = field(default_factory=list)
    measures: dict = field(default_factory=dict)


def light_and_focus(gray) -> tuple[list[Finding], dict]:
    """Luminosité, contre-jour, contraste et netteté d'une image en niveaux de gris."""
    import cv2

    height, width = gray.shape[:2]
    if width > 1280:
        gray = cv2.resize(gray, (1280, int(height * 1280 / width)))
    mean = float(gray.mean())
    burnt = float((gray >= BURNT_LEVEL).mean())
    contrast = float(gray.std())
    sharpness = float(cv2.Laplacian(gray, cv2.CV_64F).var())
    findings = []
    if mean < TOO_DARK:
        findings.append(Finding(BLOCKING, f"Image trop sombre (luminosité {mean:.0f}/255) : la salle n'est pas lisible."))
    elif mean < DARK:
        findings.append(Finding(RESERVE, f"Image sombre (luminosité {mean:.0f}/255) : vérifier le soir, lumières du service allumées."))
    if burnt > BURNT_SHARE:
        findings.append(Finding(RESERVE, f"Contre-jour ou surexposition : {burnt:.0%} de l'image est blanche (fenêtre, vitrine, spot)."))
    if contrast < FLAT_CONTRAST:
        findings.append(Finding(RESERVE, f"Image terne (contraste {contrast:.0f}) : objectif sale, vitre ou brouillard."))
    if sharpness < VERY_BLURRY:
        findings.append(Finding(BLOCKING, f"Image floue (netteté {sharpness:.0f}) : régler la mise au point ou nettoyer l'objectif."))
    elif sharpness < BLURRY:
        findings.append(Finding(RESERVE, f"Image un peu floue (netteté {sharpness:.0f}) : la vaisselle risque d'être mal vue."))
    return findings, {"luminosite": round(mean), "sature": round(burnt, 3), "contraste": round(contrast),
                      "nettete": round(sharpness)}


def table_layout(tables: list[tuple[float, float, float, float]], width: int, height: int) -> list[Finding]:
    """Ce que disent les tables détectées : combien, coupées par le bord, vues trop à plat, qui se masquent."""
    if not tables:
        return [Finding(BLOCKING, "Aucune table détectée : la caméra ne voit pas la salle, ou de trop loin.")]
    findings = []
    if len(tables) < 3:
        findings.append(Finding(RESERVE, f"Seulement {len(tables)} table(s) détectée(s) : vérifier que la caméra couvre la salle."))
    cut = [t for t in tables if t[0] <= width * EDGE_MARGIN or t[1] <= height * EDGE_MARGIN
           or t[2] >= width * (1 - EDGE_MARGIN) or t[3] >= height * (1 - EDGE_MARGIN)]
    if cut:
        findings.append(Finding(RESERVE, f"{len(cut)} table(s) coupée(s) par le bord de l'image : elles ne sont pas vues en entier."))
    ratios = sorted((t[3] - t[1]) / max(1.0, t[2] - t[0]) for t in tables)
    median = ratios[len(ratios) // 2]
    if median < FLAT_TABLE:
        findings.append(Finding(RESERVE, "Angle trop rasant : les tables sont vues presque de côté. Une vue plongeante est préférable."))
    hidden = sum(1 for i, a in enumerate(tables) for b in tables[i + 1:] if overlap(a, b) > OVERLAP)
    if hidden:
        findings.append(Finding(RESERVE, f"{hidden} paire(s) de tables se masquent l'une l'autre : un client peut en cacher un autre."))
    return findings


def overlap(a, b) -> float:
    """Part de la plus petite des deux boîtes recouverte par l'autre."""
    w = min(a[2], b[2]) - max(a[0], b[0])
    h = min(a[3], b[3]) - max(a[1], b[1])
    if w <= 0 or h <= 0:
        return 0.0
    smallest = min((a[2] - a[0]) * (a[3] - a[1]), (b[2] - b[0]) * (b[3] - b[1]))
    return w * h / smallest if smallest > 0 else 0.0


def verdict(findings: list[Finding]) -> str:
    if any(f.level == BLOCKING for f in findings):
        return BLOCKING
    return RESERVE if findings else OK


def audit_image(name: str, image, detector=None) -> CameraAudit:
    """Audit d'une image BGR. `detector` : un détecteur du boîtier, ou None pour ne juger que la lumière et la netteté."""
    import cv2

    gray = cv2.cvtColor(image, cv2.COLOR_BGR2GRAY)
    findings, measures = light_and_focus(gray)
    tables = None
    if detector is not None:
        boxes = [(d.x1, d.y1, d.x2, d.y2) for d in detector.detect(image) if d.label == "dining table"]
        tables = len(boxes)
        findings += table_layout(boxes, image.shape[1], image.shape[0])
    return CameraAudit(name, verdict(findings), tables, findings, measures)


def report(audits: list[CameraAudit]) -> str:
    lines = []
    for audit in audits:
        tables = "" if audit.tables is None else f", {audit.tables} table(s) vue(s)"
        lines.append(f"{audit.name} : {audit.verdict}{tables}")
        lines += [f"  - {f.message}" for f in audit.findings]
    verdicts = {audit.verdict for audit in audits}
    overall = BLOCKING if BLOCKING in verdicts else RESERVE if RESERVE in verdicts else OK
    lines.append("")
    lines.append(f"Bilan : {overall}." + (" Pas de pilote tant que les caméras « Non adapté » ne sont pas corrigées."
                                         if overall == BLOCKING else ""))
    return "\n".join(lines)


def main() -> None:
    import cv2

    parser = argparse.ArgumentParser(description="Audit des caméras avant un pilote")
    parser.add_argument("images", nargs="*", help="captures JPEG ou PNG, une par caméra")
    parser.add_argument("--camera", action="append", default=[], help="adresse RTSP : une image est lue puis oubliée")
    parser.add_argument("--config", help="edge.json, pour choisir le modèle (sinon RF-DETR nano)")
    parser.add_argument("--no-detect", action="store_true", help="sans modèle : lumière et netteté seulement")
    parser.add_argument("--json", action="store_true", help="rapport en JSON")
    options = parser.parse_args()
    if not options.images and not options.camera:
        parser.error("donner au moins une capture ou une adresse --camera")

    detector = None
    if not options.no_detect:
        from .detector import RfDetrDetector

        size, weights = "nano", None
        if options.config:
            from .config import load_config

            config = load_config(options.config)
            size, weights = config.model_size, config.weights
        detector = RfDetrDetector(size, weights, 0.3, {"dining table"})

    audits = []
    for path in options.images:
        image = cv2.imread(path)
        audits.append(audit_image(Path(path).name, image, detector) if image is not None
                      else CameraAudit(Path(path).name, BLOCKING, None, [Finding(BLOCKING, "Image illisible.")]))
    for number, url in enumerate(options.camera, start=1):
        capture = cv2.VideoCapture(url)
        ok, image = capture.read()
        capture.release()
        name = f"caméra {number}"   # jamais l'adresse : elle contient souvent un mot de passe
        audits.append(audit_image(name, image, detector) if ok
                      else CameraAudit(name, BLOCKING, None, [Finding(BLOCKING, "Flux injoignable.")]))
    if options.json:
        print(json.dumps([asdict(a) for a in audits], ensure_ascii=False, indent=2))
    else:
        print(report(audits))


if __name__ == "__main__":
    main()
