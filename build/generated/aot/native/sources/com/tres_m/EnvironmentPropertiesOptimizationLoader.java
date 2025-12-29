package com.tres_m;

import io.micronaut.core.optim.StaticOptimizations;
import io.micronaut.core.util.EnvironmentProperties;
import java.lang.Override;
import java.lang.String;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnvironmentPropertiesOptimizationLoader implements StaticOptimizations.Loader<EnvironmentProperties> {
  private void load0(Map<String, List<String>> env) {
    env.put("PATH", Arrays.asList("path"));
    env.put("INVOCATION_ID", Arrays.asList("invocation.id", "invocation-id"));
    env.put("XAUTHORITY", Arrays.asList("xauthority"));
    env.put("XMODIFIERS", Arrays.asList("xmodifiers"));
    env.put("GDMSESSION", Arrays.asList("gdmsession"));
    env.put("XDG_DATA_DIRS", Arrays.asList("xdg.data.dirs", "xdg.data-dirs", "xdg-data.dirs", "xdg-data-dirs"));
    env.put("INTELLIJ_TERMINAL_COMMAND_BLOCKS_REWORKED", Arrays.asList("intellij.terminal.command.blocks.reworked", "intellij.terminal.command.blocks-reworked", "intellij.terminal.command-blocks.reworked", "intellij.terminal.command-blocks-reworked", "intellij.terminal-command.blocks.reworked", "intellij.terminal-command.blocks-reworked", "intellij.terminal-command-blocks.reworked", "intellij.terminal-command-blocks-reworked", "intellij-terminal.command.blocks.reworked", "intellij-terminal.command.blocks-reworked", "intellij-terminal.command-blocks.reworked", "intellij-terminal.command-blocks-reworked", "intellij-terminal-command.blocks.reworked", "intellij-terminal-command.blocks-reworked", "intellij-terminal-command-blocks.reworked", "intellij-terminal-command-blocks-reworked"));
    env.put("SNAP_COMMON", Arrays.asList("snap.common", "snap-common"));
    env.put("SNAP_INSTANCE_KEY", Arrays.asList("snap.instance.key", "snap.instance-key", "snap-instance.key", "snap-instance-key"));
    env.put("SNAP_USER_COMMON", Arrays.asList("snap.user.common", "snap.user-common", "snap-user.common", "snap-user-common"));
    env.put("DBUS_SESSION_BUS_ADDRESS", Arrays.asList("dbus.session.bus.address", "dbus.session.bus-address", "dbus.session-bus.address", "dbus.session-bus-address", "dbus-session.bus.address", "dbus-session.bus-address", "dbus-session-bus.address", "dbus-session-bus-address"));
    env.put("ANDROID_HOME", Arrays.asList("android.home", "android-home"));
    env.put("SNAP_REVISION", Arrays.asList("snap.revision", "snap-revision"));
    env.put("XDG_CURRENT_DESKTOP", Arrays.asList("xdg.current.desktop", "xdg.current-desktop", "xdg-current.desktop", "xdg-current-desktop"));
    env.put("JOURNAL_STREAM", Arrays.asList("journal.stream", "journal-stream"));
    env.put("SSH_AGENT_PID", Arrays.asList("ssh.agent.pid", "ssh.agent-pid", "ssh-agent.pid", "ssh-agent-pid"));
    env.put("SESSION_MANAGER", Arrays.asList("session.manager", "session-manager"));
    env.put("USERNAME", Arrays.asList("username"));
    env.put("SDKMAN_DIR", Arrays.asList("sdkman.dir", "sdkman-dir"));
    env.put("LOGNAME", Arrays.asList("logname"));
    env.put("PWD", Arrays.asList("pwd"));
    env.put("MANAGERPID", Arrays.asList("managerpid"));
    env.put("IM_CONFIG_PHASE", Arrays.asList("im.config.phase", "im.config-phase", "im-config.phase", "im-config-phase"));
    env.put("SNAP_UID", Arrays.asList("snap.uid", "snap-uid"));
    env.put("GJS_DEBUG_TOPICS", Arrays.asList("gjs.debug.topics", "gjs.debug-topics", "gjs-debug.topics", "gjs-debug-topics"));
    env.put("NVM_CD_FLAGS", Arrays.asList("nvm.cd.flags", "nvm.cd-flags", "nvm-cd.flags", "nvm-cd-flags"));
    env.put("SHELL", Arrays.asList("shell"));
    env.put("LESSOPEN", Arrays.asList("lessopen"));
    env.put("FIG_TERM", Arrays.asList("fig.term", "fig-term"));
    env.put("GIO_LAUNCHED_DESKTOP_FILE", Arrays.asList("gio.launched.desktop.file", "gio.launched.desktop-file", "gio.launched-desktop.file", "gio.launched-desktop-file", "gio-launched.desktop.file", "gio-launched.desktop-file", "gio-launched-desktop.file", "gio-launched-desktop-file"));
    env.put("SDKMAN_CANDIDATES_API", Arrays.asList("sdkman.candidates.api", "sdkman.candidates-api", "sdkman-candidates.api", "sdkman-candidates-api"));
    env.put("GNOME_DESKTOP_SESSION_ID", Arrays.asList("gnome.desktop.session.id", "gnome.desktop.session-id", "gnome.desktop-session.id", "gnome.desktop-session-id", "gnome-desktop.session.id", "gnome-desktop.session-id", "gnome-desktop-session.id", "gnome-desktop-session-id"));
    env.put("GTK_MODULES", Arrays.asList("gtk.modules", "gtk-modules"));
    env.put("PROCESS_LAUNCHED_BY_CW", Arrays.asList("process.launched.by.cw", "process.launched.by-cw", "process.launched-by.cw", "process.launched-by-cw", "process-launched.by.cw", "process-launched.by-cw", "process-launched-by.cw", "process-launched-by-cw"));
    env.put("SNAP_ARCH", Arrays.asList("snap.arch", "snap-arch"));
    env.put("XDG_SESSION_DESKTOP", Arrays.asList("xdg.session.desktop", "xdg.session-desktop", "xdg-session.desktop", "xdg-session-desktop"));
    env.put("SNAP_LIBRARY_PATH", Arrays.asList("snap.library.path", "snap.library-path", "snap-library.path", "snap-library-path"));
    env.put("LS_COLORS", Arrays.asList("ls.colors", "ls-colors"));
    env.put("SHLVL", Arrays.asList("shlvl"));
    env.put("SNAP_EUID", Arrays.asList("snap.euid", "snap-euid"));
    env.put("LESSCLOSE", Arrays.asList("lessclose"));
    env.put("SNAP_NAME", Arrays.asList("snap.name", "snap-name"));
    env.put("QT_IM_MODULE", Arrays.asList("qt.im.module", "qt.im-module", "qt-im.module", "qt-im-module"));
    env.put("IJ_RESTARTER_LOG", Arrays.asList("ij.restarter.log", "ij.restarter-log", "ij-restarter.log", "ij-restarter-log"));
    env.put("JAVA_HOME", Arrays.asList("java.home", "java-home"));
    env.put("TERM", Arrays.asList("term"));
    env.put("XDG_CONFIG_DIRS", Arrays.asList("xdg.config.dirs", "xdg.config-dirs", "xdg-config.dirs", "xdg-config-dirs"));
    env.put("LANG", Arrays.asList("lang"));
    env.put("SNAP_INSTANCE_NAME", Arrays.asList("snap.instance.name", "snap.instance-name", "snap-instance.name", "snap-instance-name"));
    env.put("XDG_SESSION_TYPE", Arrays.asList("xdg.session.type", "xdg.session-type", "xdg-session.type", "xdg-session-type"));
    env.put("GRADLE_HOME", Arrays.asList("gradle.home", "gradle-home"));
    env.put("SNAP_USER_DATA", Arrays.asList("snap.user.data", "snap.user-data", "snap-user.data", "snap-user-data"));
    env.put("DISPLAY", Arrays.asList("display"));
    env.put("NVM_INC", Arrays.asList("nvm.inc", "nvm-inc"));
    env.put("SNAP_REEXEC", Arrays.asList("snap.reexec", "snap-reexec"));
    env.put("SNAP_VERSION", Arrays.asList("snap.version", "snap-version"));
    env.put("_", Arrays.asList(".", "-"));
    env.put("XDG_SESSION_CLASS", Arrays.asList("xdg.session.class", "xdg.session-class", "xdg-session.class", "xdg-session-class"));
    env.put("SDKMAN_CANDIDATES_DIR", Arrays.asList("sdkman.candidates.dir", "sdkman.candidates-dir", "sdkman-candidates.dir", "sdkman-candidates-dir"));
    env.put("SNAP_DATA", Arrays.asList("snap.data", "snap-data"));
    env.put("NVM_DIR", Arrays.asList("nvm.dir", "nvm-dir"));
    env.put("DESKTOP_SESSION", Arrays.asList("desktop.session", "desktop-session"));
    env.put("GPG_AGENT_INFO", Arrays.asList("gpg.agent.info", "gpg.agent-info", "gpg-agent.info", "gpg-agent-info"));
    env.put("SDKMAN_PLATFORM", Arrays.asList("sdkman.platform", "sdkman-platform"));
    env.put("SNAP", Arrays.asList("snap"));
    env.put("USER", Arrays.asList("user"));
    env.put("PROCESS_LAUNCHED_BY_Q", Arrays.asList("process.launched.by.q", "process.launched.by-q", "process.launched-by.q", "process.launched-by-q", "process-launched.by.q", "process-launched.by-q", "process-launched-by.q", "process-launched-by-q"));
    env.put("ANDROID_SDK_ROOT", Arrays.asList("android.sdk.root", "android.sdk-root", "android-sdk.root", "android-sdk-root"));
    env.put("SNAP_REAL_HOME", Arrays.asList("snap.real.home", "snap.real-home", "snap-real.home", "snap-real-home"));
    env.put("XDG_MENU_PREFIX", Arrays.asList("xdg.menu.prefix", "xdg.menu-prefix", "xdg-menu.prefix", "xdg-menu-prefix"));
    env.put("DESKTOP_STARTUP_ID", Arrays.asList("desktop.startup.id", "desktop.startup-id", "desktop-startup.id", "desktop-startup-id"));
    env.put("GIO_LAUNCHED_DESKTOP_FILE_PID", Arrays.asList("gio.launched.desktop.file.pid", "gio.launched.desktop.file-pid", "gio.launched.desktop-file.pid", "gio.launched.desktop-file-pid", "gio.launched-desktop.file.pid", "gio.launched-desktop.file-pid", "gio.launched-desktop-file.pid", "gio.launched-desktop-file-pid", "gio-launched.desktop.file.pid", "gio-launched.desktop.file-pid", "gio-launched.desktop-file.pid", "gio-launched.desktop-file-pid", "gio-launched-desktop.file.pid", "gio-launched-desktop.file-pid", "gio-launched-desktop-file.pid", "gio-launched-desktop-file-pid"));
    env.put("QT_ACCESSIBILITY", Arrays.asList("qt.accessibility", "qt-accessibility"));
    env.put("WINDOWPATH", Arrays.asList("windowpath"));
    env.put("TERMINAL_EMULATOR", Arrays.asList("terminal.emulator", "terminal-emulator"));
    env.put("GJS_DEBUG_OUTPUT", Arrays.asList("gjs.debug.output", "gjs.debug-output", "gjs-debug.output", "gjs-debug-output"));
    env.put("SSH_AUTH_SOCK", Arrays.asList("ssh.auth.sock", "ssh.auth-sock", "ssh-auth.sock", "ssh-auth-sock"));
    env.put("GNOME_SHELL_SESSION_MODE", Arrays.asList("gnome.shell.session.mode", "gnome.shell.session-mode", "gnome.shell-session.mode", "gnome.shell-session-mode", "gnome-shell.session.mode", "gnome-shell.session-mode", "gnome-shell-session.mode", "gnome-shell-session-mode"));
    env.put("SNAP_CONTEXT", Arrays.asList("snap.context", "snap-context"));
    env.put("XDG_RUNTIME_DIR", Arrays.asList("xdg.runtime.dir", "xdg.runtime-dir", "xdg-runtime.dir", "xdg-runtime-dir"));
    env.put("NVM_BIN", Arrays.asList("nvm.bin", "nvm-bin"));
    env.put("SNAP_COOKIE", Arrays.asList("snap.cookie", "snap-cookie"));
    env.put("HOME", Arrays.asList("home"));
  }

  @Override
  public EnvironmentProperties load() {
    Map<String, List<String>> env = new HashMap<String, List<String>>();
    load0(env);
    return EnvironmentProperties.of(env);
  }
}
