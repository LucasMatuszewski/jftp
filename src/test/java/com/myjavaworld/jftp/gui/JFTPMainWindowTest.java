package com.myjavaworld.jftp.gui;

import com.myjavaworld.jftp.JFTP;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JMenuBar;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AssertJ Swing GUI tests for the JFTP main window.
 *
 * These tests verify that the main window initializes correctly with all
 * expected structural components: menu bar, toolbar, and tabbed pane.
 *
 * The JFTP instance is created in "applet" mode (constructor arg = true) to
 * prevent System.exit() calls during disposal. We also disable the auto-update
 * check by setting the preference before window creation.
 */
class JFTPMainWindowTest {

    private FrameFixture window;
    private JFTP jftp;

    @BeforeEach
    void setUp() {
        // Disable auto-update checks to prevent network calls during tests
        JFTP.prefs.setCheckForUpdates(false);
        // Clear window bounds so the window gets a reasonable default size
        JFTP.prefs.setWindowBounds(new java.awt.Rectangle(50, 50, 800, 600));

        jftp = GuiActionRunner.execute(() -> new JFTP(true));
        window = new FrameFixture(jftp);
        window.show();
    }

    @AfterEach
    void tearDown() {
        if (window != null) {
            window.cleanUp();
        }
    }

    @Test
    void mainWindowIsShowing() {
        window.requireVisible();
    }

    @Test
    void windowTitleContainsJFTP() {
        assertThat(jftp.getTitle()).contains("JFTP");
    }

    @Test
    void menuBarIsPresent() {
        JMenuBar menuBar = jftp.getJMenuBar();
        assertThat(menuBar).isNotNull();
        // JFTP creates 6 menus: FTP, Local System, Remote System, Transfer Mode, Tools, Help
        assertThat(menuBar.getMenuCount()).isEqualTo(6);
    }

    @Test
    void toolBarIsPresent() {
        window.toolBar().requireVisible();
    }

    @Test
    void tabbedPaneIsPresent() {
        window.tabbedPane().requireVisible();
    }

    @Test
    void menuBarContainsFTPMenu() {
        JMenuBar menuBar = jftp.getJMenuBar();
        assertThat(menuBar).isNotNull();
        // First menu should be the FTP menu
        assertThat(menuBar.getMenu(0)).isNotNull();
        assertThat(menuBar.getMenu(0).getText()).isEqualTo("FTP");
    }

    @Test
    void menuBarContainsToolsMenu() {
        JMenuBar menuBar = jftp.getJMenuBar();
        assertThat(menuBar).isNotNull();
        // The 5th menu (index 4) should be Tools
        assertThat(menuBar.getMenu(4)).isNotNull();
        assertThat(menuBar.getMenu(4).getText()).isEqualTo("Tools");
    }

    @Test
    void menuBarContainsHelpMenu() {
        JMenuBar menuBar = jftp.getJMenuBar();
        assertThat(menuBar).isNotNull();
        // The 6th menu (index 5) should be Help
        assertThat(menuBar.getMenu(5)).isNotNull();
        assertThat(menuBar.getMenu(5).getText()).isEqualTo("Help");
    }

    @Test
    void tabbedPaneStartsWithNoTabs() {
        // We did not call newSession(), so the tabbed pane should be empty
        JTabbedPane tabs = window.tabbedPane().target();
        assertThat(tabs.getTabCount()).isZero();
    }
}
