"""exteraGram-style helpers (shim)."""

import yundygram


def log(msg):
    yundygram._bridge.log("plugin", str(msg))


def run_on_ui_thread(fn, delay=0):
    fn()
