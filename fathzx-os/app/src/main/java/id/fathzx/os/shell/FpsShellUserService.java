package id.fathzx.os.shell;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

public final class FpsShellUserService extends IFpsShell.Stub {
    @Override
    public String exec(String[] args) {
        if (args == null || args.length == 0) return "";
        Process process = null;
        try {
            process = new ProcessBuilder(args).redirectErrorStream(true).start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (output.length() < 48000) output.append(line).append('\n');
                }
            }
            if (!process.waitFor(2500, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                return output + "\n[timeout]";
            }
            return output.toString();
        } catch (Exception e) {
            if (process != null) process.destroyForcibly();
            return "[error] " + e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }
    @Override
    public void destroy() { System.exit(0); }
}
