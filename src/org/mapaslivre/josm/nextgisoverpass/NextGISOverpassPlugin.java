// SPDX-License-Identifier: GPL-2.0-or-later
// Copyright (C) 2026 Raphael de Assis <raphael@umbraosm.com.br>
// Plugin NextGISOverpass para o JOSM. Veja o arquivo LICENSE.
package org.mapaslivre.josm.nextgisoverpass;

import static org.openstreetmap.josm.tools.I18n.tr;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.JMenu;

import org.openstreetmap.josm.actions.JosmAction;
import org.openstreetmap.josm.gui.MainApplication;
import org.openstreetmap.josm.gui.MainMenu;
import org.openstreetmap.josm.plugins.Plugin;
import org.openstreetmap.josm.plugins.PluginInformation;
import org.openstreetmap.josm.tools.Shortcut;

/**
 * Plugin NextGISOverpass: consultas Overpass no servidor da NextGIS
 * (overpass.nextgis.com) usando a chave de API de cada usuário.
 * Cria o menu "NextGIS Overpass" na barra de menus do JOSM.
 */
public class NextGISOverpassPlugin extends Plugin {

    private static String version = "?";

    public NextGISOverpassPlugin(PluginInformation info) {
        super(info);
        if (info != null && info.version != null) {
            version = info.version;
        }

        MainMenu menuBar = MainApplication.getMenu();
        JMenu menu = new JMenu(tr("NextGIS Overpass"));
        menu.setMnemonic(KeyEvent.VK_N);
        MainMenu.add(menu, new NextGISQueryAction());
        MainMenu.add(menu, new ConfigureKeyAction());
        menu.addSeparator();
        MainMenu.add(menu, new AboutAction());

        // Coloca o menu antes do último menu da barra (Ajuda)
        int pos = Math.max(0, menuBar.getMenuCount() - 1);
        menuBar.add(menu, pos);
        menuBar.revalidate();
        menuBar.repaint();
    }

    /** Versão do plugin, lida do manifesto do .jar. */
    static String getVersion() {
        return version;
    }

    /** Item "Sobre" do menu. */
    static class AboutAction extends JosmAction {
        AboutAction() {
            super(tr("Sobre o NextGIS Overpass..."), (String) null,
                    tr("Desenvolvedor, contato e licença do plugin"),
                    Shortcut.registerShortcut("tools:nextgisoverpass_about",
                            tr("NextGIS Overpass: sobre"),
                            KeyEvent.CHAR_UNDEFINED, Shortcut.NONE),
                    false);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            AboutDialog.show(MainApplication.getMainFrame());
        }
    }
}
