__id__ = "send_guard"
__name__ = "Send guard"
__description__ = "Cancels messages that contain words from your stop-list (e.g. card numbers, passwords)."
__author__ = "YundyGram"
__version__ = "1.0"
__api_version__ = 1
__permissions__ = ["messages.outgoing"]

import re
from yundygram import Plugin, text, switch, info

CARD = re.compile(r"\b(?:\d[ -]?){13,19}\b")


class SendGuard(Plugin):
    def settings(self):
        return [
            switch("cards", "Block card-like numbers", True),
            text("words", "Stop words (comma separated)", ""),
            info("A blocked message is not sent; the reason is shown as a toast."),
        ]

    def on_send_message(self, msg, dialog_id):
        if self.get("cards", True) and CARD.search(msg):
            self.toast("Send guard: looks like a card number, not sent")
            return None
        words = [w.strip().lower() for w in self.get("words", "").split(",") if w.strip()]
        low = msg.lower()
        for w in words:
            if w in low:
                self.toast("Send guard: stop word '%s', not sent" % w)
                return None
        return msg
