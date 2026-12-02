"""Ce qui sort du boîtier : la liste des champs de docs/CONFORMITE.md, vérifiée sur un service simulé.

Si ce test échoue, un champ a été ajouté à un message : mettre à jour docs/CONFORMITE.md (et l'analyse
d'impact) avant de changer la liste ci-dessous.
"""
import dataclasses
import json

from restovision_edge.config import load_config
from restovision_edge.health import Heartbeat
from restovision_edge.pipeline import Pipeline, layout_event
from restovision_edge.simulate import scenario

# Champs communs à tous les messages, puis champs propres à chaque type (docs/CONFORMITE.md, section 2).
COMMON = {"type", "restaurantId", "zoneId", "timestamp"}
ALLOWED = {
    "TABLE_STATE": {"state", "previousState", "persons", "dishes"},
    "QUEUE": {"persons", "estimatedWaitSeconds"},
    "EXIT": {"blocked", "obstacles"},
    "PLATE_RETURN": {"servedFood", "leftFood"},
    "LAYOUT": {"zones"},
    "HEARTBEAT": {"boxId", "source", "fps", "version", "uptimeSeconds", "buffered", "updateError"},
}


def all_messages():
    """Tous les messages d'un service simulé, avec un identifiant de suivi sur chaque personne détectée."""
    config = load_config("config/edge.example.json")
    pipeline = Pipeline(config)
    messages = [layout_event(config, 1000.0).to_json()]
    for detections, elapsed in scenario(config, cycles=2):
        tracked = [dataclasses.replace(d, track_id=index) for index, d in enumerate(detections)]
        messages += [event.to_json() for event in pipeline.process(tracked, 1000.0 + elapsed)]
    heartbeat = Heartbeat(config.restaurant_id, "boitier-test", "simulateur", clock=lambda: 1000.0)
    messages.append(heartbeat.due(buffered=3, update_error="signature invalide").to_json())
    return messages


def test_every_message_only_carries_the_documented_fields():
    messages = all_messages()
    assert {m["type"] for m in messages} >= {"LAYOUT", "TABLE_STATE", "QUEUE"}
    for message in messages:
        assert message["type"] in ALLOWED, f"type de message non documenté : {message['type']}"
        extra = set(message) - COMMON - ALLOWED[message["type"]]
        assert not extra, f"champ non documenté dans {message['type']} : {extra}"


def test_no_tracking_id_and_no_image_leave_the_box():
    for message in all_messages():
        text = json.dumps(message)
        assert "track" not in text.lower()
        assert len(text) < 4000   # des comptages et des contours de zones, jamais une image
