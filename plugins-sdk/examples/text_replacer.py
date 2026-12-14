__id__ = "text_replacer"
__name__ = "Text replacer"
__description__ = "Replaces shortcuts in outgoing messages: :shrug: -> ¯\\_(ツ)_/¯ and your own pair."
__author__ = "YundyGram"
__version__ = "1.0"
__api_version__ = 1
__permissions__ = ["messages.outgoing"]

from yundygram import Plugin, header, switch, text, info

BUILTIN = {":shrug:": "¯\\_(ツ)_/¯", ":tf:": "(╯°□°)╯︵ ┻━┻", ":lenny:": "( ͡° ͜ʖ ͡°)"}


class TextReplacer(Plugin):
    def settings(self):
        return [
            switch("builtin", "Built-in shortcuts (:shrug:, :tf:, :lenny:)", True),
            header("Custom"),
            text("from", "Replace", ""),
            text("to", "With", ""),
            info("Applied to your outgoing text messages only."),
        ]

    def on_send_message(self, msg, dialog_id):
        if self.get("builtin", True):
            for k, v in BUILTIN.items():
                msg = msg.replace(k, v)
        src = self.get("from", "")
        if src:
            msg = msg.replace(src, self.get("to", ""))
        return msg
