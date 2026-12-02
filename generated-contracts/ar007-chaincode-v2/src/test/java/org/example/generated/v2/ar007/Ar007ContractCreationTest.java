package org.example.generated.v2.ar007;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.protobuf.ByteString;
import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.protos.msp.SerializedIdentity;
import org.hyperledger.fabric.shim.ChaincodeStub;
import org.junit.jupiter.api.Test;

class Ar007ContractCreationTest {
    private final Ar007Contract contract = new Ar007Contract();
    private final ChaincodeStub stub = stubWithCreator();
    private final Context ctx = new Context(stub);

    private static ChaincodeStub stubWithCreator() {
        ChaincodeStub stub = mock(ChaincodeStub.class);
        byte[] creator = SerializedIdentity.newBuilder()
                .setMspid("Org1MSP")
                .setIdBytes(ByteString.copyFromUtf8(testCertificate()))
                .build()
                .toByteArray();
        when(stub.getCreator()).thenReturn(creator);
        return stub;
    }

    private static String testCertificate() {
        return "-----BEGIN CERTIFICATE-----\n"
                + "MIIC2DCCAn6gAwIBAgIUTfcXDyxCS+2EQnznfjERUo4Vri8wCgYIKoZIzj0EAwIw\n"
                + "aDELMAkGA1UEBhMCVVMxFzAVBgNVBAgTDk5vcnRoIENhcm9saW5hMRQwEgYDVQQK\n"
                + "EwtIeXBlcmxlZGdlcjEPMA0GA1UECxMGRmFicmljMRkwFwYDVQQDExBmYWJyaWMt\n"
                + "Y2Etc2VydmVyMB4XDTIxMDkyMDExNDEwMFoXDTIyMDkyMDExNDYwMFowYTELMAkG\n"
                + "A1UEBhMCVVMxFzAVBgNVBAgTDk5vcnRoIENhcm9saW5hMRQwEgYDVQQKEwtIeXBl\n"
                + "cmxlZGdlcjEOMAwGA1UECxMFYWRtaW4xEzARBgNVBAMTCm9yZzEtYWRtaW4wWTAT\n"
                + "BgcqhkjOPQIBBggqhkjOPQMBBwNCAAT8zvJEg3FgJ5iUA5GO+n/j48bL83STpz7N\n"
                + "TqejWIZNVTraxE4fjT6traKiswme7gT2NY9Jl0Dj4tbif9l2I9+Oo4IBCzCCAQcw\n"
                + "DgYDVR0PAQH/BAQDAgeAMAwGA1UdEwEB/wQCMAAwHQYDVR0OBBYEFO1zWPynvyER\n"
                + "n9ml6XV5VvC9tIjTMB8GA1UdIwQYMBaAFPbIrI+lh8KayoRpW1YStWMhzJZSMCcG\n"
                + "A1UdEQQgMB6CHG9yZzEtdGxzLWNhLTg1NjdiOTg5OWYtdzU3amYwfgYIKgMEBQYH\n"
                + "CAEEcnsiYXR0cnMiOnsiYWJhYy5pbml0IjoidHJ1ZSIsImFkbWluIjoidHJ1ZSIs\n"
                + "ImhmLkFmZmlsaWF0aW9uIjoiIiwiaGYuRW5yb2xsbWVudElEIjoib3JnMS1hZG1p\n"
                + "biIsImhmLlR5cGUiOiJhZG1pbiJ9fTAKBggqhkjOPQQDAgNIADBFAiEAv99I2J9t\n"
                + "WtOmIzpYix8OFl4Z+ZGRHtay83ux//sZP+MCID02hFqnNpOL/ggGFaDVpVQ/eu0t\n"
                + "KTfVxZEMyZnJtAhp\n"
                + "-----END CERTIFICATE-----\n";
    }

    @Test
    void createsProcessAndPersistsInitialState() {
        when(stub.getStringState("PROC_V2_case-001")).thenReturn("");

        ProcessState state = contract.CreateProcess(ctx, "case-001");

        assertEquals("case-001", state.getProcessId());
        assertFalse(state.getActiveNodeIds().isEmpty());
        verify(stub).putStringState(eq("PROC_V2_case-001"), contains("case-001"));
    }
}
