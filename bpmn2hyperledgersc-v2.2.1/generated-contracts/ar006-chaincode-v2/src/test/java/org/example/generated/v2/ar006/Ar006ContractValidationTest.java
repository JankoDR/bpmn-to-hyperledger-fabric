package org.example.generated.v2.ar006;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.protobuf.ByteString;
import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.protos.msp.SerializedIdentity;
import org.hyperledger.fabric.shim.ChaincodeException;
import org.hyperledger.fabric.shim.ChaincodeStub;
import org.junit.jupiter.api.Test;

class Ar006ContractValidationTest {
    private final Ar006Contract contract = new Ar006Contract();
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
    void rejectsDuplicateProcessId() {
        when(stub.getStringState("PROC_V2_case-003")).thenReturn("{\"processId\":\"case-003\"}");

        assertThrows(ChaincodeException.class, () -> contract.CreateProcess(ctx, "case-003"));
        verify(stub, never()).putStringState(anyString(), anyString());
    }

    @Test
    void rejectsMissingProcessRead() {
        when(stub.getStringState("PROC_V2_missing")).thenReturn("");

        assertThrows(ChaincodeException.class, () -> contract.ReadProcess(ctx, "missing"));
    }
}
