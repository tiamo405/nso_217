import unittest
from types import SimpleNamespace

import open_item_and_bo_do_ra_dat as oi


class FakeClient:
    def __init__(self, bag):
        self.bag = bag
        self.sold = []

    def sell_item(self, slot, quantity):
        self.sold.append(slot)
        self.bag[slot] = None
        return True


def item(i, tid, lock=True):
    return SimpleNamespace(index=i, template_id=tid, name=f"i{tid}", quantity=1, is_lock=lock)


class BagFullTest(unittest.TestCase):
    def test_only_new_items_are_deleted(self):
        # slot 0: đồ cũ, slot 1: item cần mở (1066), slot 2-3: đồ mới nhận
        client = FakeClient([item(0, 5), item(1, 1066), item(2, 7), item(3, 8)])
        freed = oi.free_bag_space(client, keep_slots={0, 1}, item_ids={1066})
        self.assertEqual(freed, 2)
        self.assertEqual(client.sold, [3, 2])
        self.assertIsNotNone(client.bag[0])
        self.assertIsNotNone(client.bag[1])

    def test_new_open_item_stack_is_kept(self):
        client = FakeClient([item(0, 1066), None])
        self.assertEqual(oi.free_bag_space(client, keep_slots=set(), item_ids={1066}), 0)

    def test_bag_full_message(self):
        self.assertTrue(oi.is_bag_full_message("Hành trang không đủ chỗ trống"))
        self.assertFalse(oi.is_bag_full_message("Không thể sử dụng"))


if __name__ == "__main__":
    unittest.main()
