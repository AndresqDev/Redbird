package me.qiooip.verification.mockbukkit;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.command.ConsoleCommandSenderMock;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

public class LazarusLoadSpikeTest {

    private static final String LEGACY_CLASS = "me.qiooip.lazarus.Lazarus";

    @Test
    public void loadsLegacyLazarusPluginInMockBukkit() throws Exception {
        StringBuilder report = new StringBuilder();
        report.append("legacyClass=").append(LEGACY_CLASS).append('\n');

        ServerMock server = MockBukkit.mock();
        try {
            Class<?> rawPluginClass = Class.forName(LEGACY_CLASS);
            report.append("classLoaded=true\n");
            report.append("javaPluginSubclass=").append(JavaPlugin.class.isAssignableFrom(rawPluginClass)).append('\n');
            report.append("classLoader=").append(rawPluginClass.getClassLoader()).append('\n');

            @SuppressWarnings("unchecked")
            Class<? extends JavaPlugin> pluginClass = (Class<? extends JavaPlugin>) rawPluginClass;

            JavaPlugin plugin = MockBukkit.load(pluginClass);
            report.append("loadCompleted=true\n");
            report.append("pluginEnabled=").append(plugin.isEnabled()).append('\n');
            report.append("dataFolder=").append(plugin.getDataFolder()).append('\n');
            this.appendConsoleMessages(server, report);
            this.writeReport(report);
            System.out.println(report);
        } catch (Throwable failure) {
            report.append("loadCompleted=false\n");
            report.append("firstBlockerType=").append(failure.getClass().getName()).append('\n');
            report.append("firstBlockerMessage=").append(String.valueOf(failure.getMessage())).append('\n');
            report.append("firstBlockerCauseType=").append(rootCause(failure).getClass().getName()).append('\n');
            report.append("firstBlockerCauseMessage=").append(String.valueOf(rootCause(failure).getMessage())).append('\n');
            report.append("firstBlockerStackTrace:\n");
            StringWriter stackTrace = new StringWriter();
            failure.printStackTrace(new PrintWriter(stackTrace));
            report.append(stackTrace);
            this.appendConsoleMessages(server, report);
            this.writeReport(report);
            System.out.println(report);
            throw new AssertionError("Legacy Lazarus plugin did not load in MockBukkit: " + failure, failure);
        } finally {
            if (MockBukkit.isMocked()) {
                MockBukkit.unload();
            }
        }
    }

    private void appendConsoleMessages(ServerMock server, StringBuilder report) {
        report.append("consoleMessages:\n");
        if (server.getConsoleSender() instanceof ConsoleCommandSenderMock) {
            ConsoleCommandSenderMock console = (ConsoleCommandSenderMock) server.getConsoleSender();
            for (String message : console.messages) {
                report.append(message).append('\n');
            }
        }
    }

    private void writeReport(StringBuilder report) throws Exception {
        File directory = new File("target/mockbukkit-spike");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("Could not create " + directory);
        }
        File target = new File(directory, "legacy-load-result.txt");
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8))) {
            writer.print(report);
        }
    }

    private static Throwable rootCause(Throwable failure) {
        Throwable current = failure;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }
}
