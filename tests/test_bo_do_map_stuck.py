"""Hai script bỏ đồ mượn hàm đi map của OfflineExpClient: kẹt map phải hồi sinh được."""
import re
import struct
import inspect
import unittest
from unittest import mock

import bo_do_ra_dat as bodo
import nhanexp_and_doiyenquaxu as nhanexp
import open_item_and_bo_do_ra_dat as openitem
from map_graph import MAP_GRAPH

START, TARGET = next(
    (a, b) for a, near in MAP_GRAPH.items() for b in near
    if not (a in nhanexp.VILLAGE_MAPS and b in nhanexp.VILLAGE_MAPS)
    and not (a in nhanexp.SCHOOL_MENU_IDS and b in nhanexp.SCHOOL_MENU_IDS)
)
CLIENTS = (bodo.DropItemClient, openitem.DropItemClient)


def utf(text):
    raw = text.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def map_packet(map_id):
    return struct.pack("4b", map_id, 0, 0, 0) + utf("m") + struct.pack(">bhh5b", 0, 10, 10, 0, 0, 0, 0, 0)


class MapStuckTest(unittest.TestCase):
    def travel(self, cls, packets, lost=False):
        client = cls("game", 1)
        client.connected = True
        client.map_state.map_id = START
        client.map_state.waypoints = [nhanexp.Waypoint(0, 0, 10, 10)] * len(MAP_GRAPH[START])
        sent, queue = [], list(packets)

        def receive(_timeout=None):
            if queue:
                return queue.pop(0)
            client.connected = not lost
            return None, None

        client.receive = receive
        client.send = lambda message: sent.append(message.command)
        client.drain = lambda _seconds: None
        with mock.patch.object(nhanexp.time, "sleep"):
            return client.move_to_map(TARGET), sent, client

    def test_blocked_map_revives_then_continues(self):
        blocked = (-26, utf("Bạn chưa thể đến khu vực này"))
        for cls in CLIENTS:
            with self.subTest(cls=cls.__module__):
                ok, sent, client = self.travel(
                    cls, [blocked, (-11, b""), (-18, map_packet(TARGET))])
                self.assertTrue(ok)
                self.assertIn(nhanexp.CMD_RETURN_TOWN_FROM_DEAD, sent)
                self.assertTrue(client.suicided)

    def test_lost_connection_while_reviving_fails_cleanly(self):
        blocked = (-26, utf("Bạn chưa thể đến khu vực này"))
        for cls in CLIENTS:
            with self.subTest(cls=cls.__module__):
                self.assertFalse(self.travel(cls, [blocked], lost=True)[0])

    def test_borrowed_methods_have_everything_they_use(self):
        for cls in CLIENTS:
            client = cls("game", 1)
            for name, func in vars(cls).items():
                if not inspect.isfunction(func) or "OfflineExpClient" not in func.__qualname__:
                    continue
                for attr in set(re.findall(r"self\.(\w+)", inspect.getsource(func))):
                    self.assertTrue(hasattr(client, attr), f"{cls.__module__}.{name} thiếu {attr}")


if __name__ == "__main__":
    unittest.main()
