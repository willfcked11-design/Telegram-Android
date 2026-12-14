package org.telegram.messenger.yundygram;

import org.telegram.tgnet.TLRPC;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** Human-readable trace of the sign-in flow (class names are obfuscated in release builds). */
public final class YundyLoginTrace {

    private YundyLoginTrace() {}

    private static final ArrayList<String> lines = new ArrayList<>();

    public static synchronized void add(String s) {
        lines.add(new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date()) + " " + s);
        while (lines.size() > 40) lines.remove(0);
    }

    public static synchronized String dump() {
        return String.join("\n", lines);
    }

    public static synchronized void clear() {
        lines.clear();
    }

    public static String describe(Object o) {
        if (o == null) return "null";
        if (o instanceof TLRPC.TL_auth_sentCodePaymentRequired) return "sentCodePaymentRequired";
        if (o instanceof TLRPC.TL_auth_sentCodeSuccess) return "sentCodeSuccess";
        if (o instanceof TLRPC.auth_SentCode) {
            TLRPC.auth_SentCode r = (TLRPC.auth_SentCode) o;
            return "sentCode type=" + describe(r.type) + " next=" + (r.next_type == null ? "-" : r.next_type.getClass().getSimpleName()) + " timeout=" + r.timeout;
        }
        if (o instanceof TLRPC.TL_auth_sentCodeTypeApp) return "App";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeSms) return "Sms";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeCall) return "Call";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeFlashCall) return "FlashCall";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeMissedCall) return "MissedCall";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeFirebaseSms) {
            TLRPC.TL_auth_sentCodeTypeFirebaseSms f = (TLRPC.TL_auth_sentCodeTypeFirebaseSms) o;
            return "FirebaseSms(integrity=" + (f.play_integrity_nonce != null) + ", safetynet=" + (f.nonce != null) + ", verified=" + f.verifiedFirebase + ")";
        }
        if (o instanceof TLRPC.TL_auth_sentCodeTypeFragmentSms) return "FragmentSms";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeEmailCode) return "EmailCode";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeSetUpEmailRequired) return "SetUpEmailRequired";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeSmsWord) return "SmsWord";
        if (o instanceof TLRPC.TL_auth_sentCodeTypeSmsPhrase) return "SmsPhrase";
        if (o instanceof TLRPC.TL_error) return "error " + ((TLRPC.TL_error) o).code + " " + ((TLRPC.TL_error) o).text;
        return o.getClass().getName();
    }
}
