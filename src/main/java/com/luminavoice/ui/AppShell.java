package com.luminavoice.ui;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;

/**
 * Use the @Push annotation with the AppShellConfigurator to enable
 * server-side push for real-time updates.
 */
@Push
public class AppShell implements AppShellConfigurator {
}
