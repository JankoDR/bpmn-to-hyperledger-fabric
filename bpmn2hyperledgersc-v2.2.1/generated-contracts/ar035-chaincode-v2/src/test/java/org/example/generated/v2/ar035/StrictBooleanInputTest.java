package org.example.generated.v2.ar035;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;
import org.hyperledger.fabric.shim.ChaincodeException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import com.owlike.genson.Genson;
import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.shim.ChaincodeStub;

class StrictBooleanInputTest {
    private boolean parse(String value) throws Throwable {
        Method method = Ar035Contract.class.getDeclaredMethod("parseBoolean", String.class, String.class);
        method.setAccessible(true);
        try {
            return (Boolean) method.invoke(null, "flag", value);
        } catch (InvocationTargetException ex) {
            throw ex.getCause();
        }
    }

    @Test
    void acceptsExplicitBooleanAliases() throws Throwable {
        for (String value : new String[]{"true", "1", "yes", "on", " TRUE "}) assertTrue(parse(value));
        for (String value : new String[]{"false", "0", "no", "off", " FALSE "}) assertFalse(parse(value));
    }

    @Test
    void rejectsInvalidBlankAndNullValues() {
        for (String value : new String[]{"INVALID", "123", "", "  ", null}) {
            ChaincodeException ex = assertThrows(ChaincodeException.class, () -> parse(value));
            assertTrue(ex.getMessage().contains("Boolean"));
            assertTrue(ex.getMessage().contains("flag"));
        }
    }

    @Test
    void jsonBooleanAndStringAliasesAreRead() throws Exception {
        Method method = Ar035Contract.class.getDeclaredMethod("parseMetadata", String.class);
        method.setAccessible(true);
        Object contract = Ar035Contract.class.getDeclaredConstructor().newInstance();
        java.util.Map<?, ?> metadata = (java.util.Map<?, ?>) method.invoke(contract,
            "{\"a\":true,\"b\":false,\"c\":\"on\"}");
        assertEquals("true", metadata.get("a"));
        assertEquals("false", metadata.get("b"));
        assertEquals("on", metadata.get("c"));
    }

    @Test
    void localeDoesNotChangeParsing() throws Throwable {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertTrue(parse(" TRUE "));
            assertFalse(parse("OFF"));
        } finally {
            Locale.setDefault(original);
        }
    }
    @Test
    void rejectsInvalidOrMissingBooleanWithoutLedgerWrite() {
        Ar035Contract contract = new Ar035Contract();
        ChaincodeStub stub = mock(ChaincodeStub.class);
        Context ctx = mock(Context.class);
        when(ctx.getStub()).thenReturn(stub);
        ProcessState state = new ProcessState();
        state.setProcessId("boolean-test");
        state.getActiveNodeIds().add("TN01");
        String original = new Genson().serialize(state);
        when(stub.getStringState("PROC_V2_boolean-test")).thenReturn(original);
        String variable = "isApproved";
        for (String payload : new String[]{
                new Genson().serialize(java.util.Map.of(variable, "INVALID")),
                new Genson().serialize(java.util.Map.of(variable, "")),
                "{\"" + variable + "\":null}",
                "{}"}) {
            ChaincodeException ex = assertThrows(ChaincodeException.class,
                () -> contract.CompleteActivity(ctx, "boolean-test", "TN01", payload));
            assertTrue(ex.getMessage().contains("Boolean"));
            verify(stub, never()).putStringState(anyString(), anyString());
            assertEquals(original, stub.getStringState("PROC_V2_boolean-test"));
        }
    }
}
