package abilliontrillionstars.movesthemind.casting;

import at.petrak.hexcasting.api.casting.mishaps.Mishap;

/**
 * Hex Casting's Kotlin code doesn't declare its exceptions, so Java code throws mishaps through here.
 * (Was a Kotlin file upstream; rewritten in Java so the port has no Kotlin sources.)
 */
public final class JavaMishapThrower {
    private JavaMishapThrower() {}

    public static void throwMishap(Mishap mishap) {
        JavaMishapThrower.<RuntimeException>sneakyThrow(mishap);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        throw (T) t;
    }
}
