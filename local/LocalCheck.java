import com.example.demo.VersionInfo;
public class LocalCheck {
    public static void main(String[] args) {
        for (String version : new String[]{"v1", "v2"}) {
            var response = VersionInfo.info(version, "local-test");
            if (!version.equals(response.get("version")) || !"local-test".equals(response.get("pod"))
                || !"Hello from Spring Boot on Kubernetes!".equals(response.get("message"))) throw new AssertionError(response);
            System.out.println("PASS: " + version + " response");
            System.out.println("message: " + response.get("message"));
            System.out.println("version: " + response.get("version") + " | pod: " + response.get("pod"));
        }
    }
}
