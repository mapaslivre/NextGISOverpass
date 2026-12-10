// SPDX-License-Identifier: MIT
package org.mapaslivre.josm.nextgisoverpass;

import org.openstreetmap.josm.gui.MainApplication;
import org.openstreetmap.josm.gui.MainMenu;
import org.openstreetmap.josm.plugins.Plugin;
import org.openstreetmap.josm.plugins.PluginInformation;

/**
 * Plugin NextGISOverpass: consultas Overpass no servidor da NextGIS
 * (overpass.nextgis.com) usando a chave de API de cada usuário.
 */
public class NextGISOverpassPlugin extends Plugin {

    public NextGISOverpassPlugin(PluginInformation info) {
        super(info);
        MainMenu menu = MainApplication.getMenu();
        MainMenu.add(menu.moreToolsMenu, new NextGISQueryAction());
        MainMenu.add(menu.moreToolsMenu, new ConfigureKeyAction());
    }
}
