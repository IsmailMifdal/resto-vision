"""Audit des caméras : images fabriquées et faux détecteur, sans télécharger de modèle."""
import pytest

np = pytest.importorskip("numpy")
cv2 = pytest.importorskip("cv2")

from restovision_edge.audit import BLOCKING, OK, RESERVE, audit_image, report, table_layout  # noqa: E402
from restovision_edge.models import Detection  # noqa: E402


def sharp_room(mean=130):
    """Une « salle » nette et bien éclairée : un damier de détails autour d'une luminosité moyenne."""
    rng = np.random.default_rng(0)
    image = np.clip(rng.normal(mean, 45, (720, 1280)), 0, 255).astype(np.uint8)
    return cv2.cvtColor(image, cv2.COLOR_GRAY2BGR)


class FakeDetector:
    def __init__(self, boxes):
        self.boxes = boxes

    def detect(self, frame, now=None):
        return [Detection("dining table", *box) for box in self.boxes] + [Detection("person", 0, 0, 10, 10)]


GOOD_TABLES = [(100, 200, 300, 380), (400, 200, 600, 380), (700, 200, 900, 380), (300, 450, 500, 640)]


def test_a_good_camera_is_ok():
    audit = audit_image("salle", sharp_room(), FakeDetector(GOOD_TABLES))
    assert audit.verdict == OK and audit.tables == 4 and audit.findings == []


def test_a_dark_room_is_not_suitable():
    audit = audit_image("cave", sharp_room(mean=20), None)
    assert audit.verdict == BLOCKING
    assert any("sombre" in f.message for f in audit.findings)


def test_a_blurred_image_is_not_suitable():
    blurred = cv2.GaussianBlur(sharp_room(), (31, 31), 12)
    audit = audit_image("floue", blurred, None)
    assert audit.verdict == BLOCKING and any("floue" in f.message for f in audit.findings)


def test_backlight_is_a_reserve():
    image = sharp_room()
    image[:, :300] = 255   # une vitrine en plein soleil
    audit = audit_image("vitrine", image, None)
    assert audit.verdict == RESERVE and any("Contre-jour" in f.message for f in audit.findings)


def test_tables_seen_flat_cut_or_hidden_are_reserves():
    flat = [(100, 300, 400, 340), (420, 300, 720, 345), (740, 300, 1040, 342)]
    assert any("rasant" in f.message for f in table_layout(flat, 1280, 720))
    cut = GOOD_TABLES + [(1100, 200, 1280, 380)]
    assert any("coupée" in f.message for f in table_layout(cut, 1280, 720))
    hidden = GOOD_TABLES + [(120, 220, 310, 390)]
    assert any("masquent" in f.message for f in table_layout(hidden, 1280, 720))
    assert all(f.level == RESERVE for f in table_layout(flat + cut, 1280, 720))


def test_no_table_at_all_is_not_suitable():
    audit = audit_image("mur", sharp_room(), FakeDetector([]))
    assert audit.verdict == BLOCKING and audit.tables == 0


def test_the_report_gives_a_verdict_per_camera_and_overall():
    audits = [audit_image("salle 1", sharp_room(), FakeDetector(GOOD_TABLES)),
              audit_image("salle 2", sharp_room(mean=20), None)]
    text = report(audits)
    assert "salle 1 : OK, 4 table(s) vue(s)" in text
    assert "salle 2 : Non adapté" in text
    assert text.splitlines()[-1].startswith("Bilan : Non adapté.")
