import com.android.apksig.ApkVerifier;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.cert.X509Certificate;
import java.util.HexFormat;
import java.util.List;

/** Verify the actual APK signer, without depending on apksigner's human-readable CLI format. */
class VerifyQaSigner {
    private static byte[] signer(String apk) throws Exception {
        ApkVerifier.Result result = new ApkVerifier.Builder(new File(apk)).build().verify();
        if (!result.isVerified()) {
            throw new IllegalStateException("APK signature verification failed: " + apk);
        }
        List<X509Certificate> certificates = result.getSignerCertificates();
        if (certificates.size() != 1) {
            throw new IllegalStateException("Expected exactly one verified APK signer: " + certificates.size());
        }
        return certificates.get(0).getEncoded();
    }

    private static String fingerprint(byte[] certificate) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(certificate));
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2 && args.length != 3) {
            throw new IllegalArgumentException("Usage: VerifyQaSigner.java candidate.apk expected.der [reference.apk]");
        }
        byte[] actual = signer(args[0]);
        byte[] expected = Files.readAllBytes(Path.of(args[1]));
        if (!MessageDigest.isEqual(actual, expected)) {
            throw new IllegalStateException("Candidate signer " + fingerprint(actual)
                    + " differs from expected signer " + fingerprint(expected));
        }
        if (args.length == 3 && !MessageDigest.isEqual(actual, signer(args[2]))) {
            throw new IllegalStateException("Candidate signer differs from the verified main APK signer");
        }
        System.out.println("Verified matching APK certificate SHA-256: " + fingerprint(actual));
    }
}
