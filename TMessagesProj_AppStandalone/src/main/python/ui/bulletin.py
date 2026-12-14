"""exteraGram-style bulletins (shim): shown as short toasts."""

import yundygram


class BulletinHelper:
    @staticmethod
    def show_info(text, fragment=None):
        yundygram._bridge.toast(str(text))

    @staticmethod
    def show_error(text, fragment=None):
        yundygram._bridge.toast(str(text))

    @staticmethod
    def show_success(text, fragment=None):
        yundygram._bridge.toast(str(text))
