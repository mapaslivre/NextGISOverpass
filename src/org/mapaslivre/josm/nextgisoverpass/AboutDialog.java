// SPDX-License-Identifier: GPL-2.0-or-later
// Copyright (C) 2026 Raphael de Assis <raphael@umbraosm.com.br>
// Plugin NextGISOverpass para o JOSM. Veja o arquivo LICENSE.
package org.mapaslivre.josm.nextgisoverpass;

import static org.openstreetmap.josm.tools.I18n.tr;

import java.awt.Component;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

/**
 * Janela "Sobre" do plugin: desenvolvedor, contato, data de criação e licença.
 */
final class AboutDialog {

    static final String DEVELOPER = "Raphael de Assis";
    static final String EMAIL = "raphael@umbraosm.com.br";
    static final String OSM_USER = "raphaelmirc";
    static final String CREATED = "10/12/2026";
    static final String LICENSE = "GNU GPL v2 ou posterior (GPL-2.0-or-later)";
    static final String REPO = "https://github.com/mapaslivre/NextGISOverpass";

    private AboutDialog() {
        // classe utilitária
    }

    static void show(Component parent) {
        String version = NextGISOverpassPlugin.getVersion();
        String html = "<html><body style='width:340px'>"
                + "<h2 style='margin:0'>NextGIS Overpass</h2>"
                + "<p>" + tr("Plugin para o JOSM que faz consultas Overpass no servidor da NextGIS "
                        + "(overpass.nextgis.com) com a chave de API de cada usuário.") + "</p>"
                + "<br><table cellpadding='2'>"
                + row(tr("Versão:"), version)
                + row(tr("Desenvolvedor:"), DEVELOPER)
                + row(tr("Contato:"), EMAIL)
                + row(tr("ID OSM:"), OSM_USER)
                + row(tr("Criado em:"), CREATED)
                + row(tr("Licença:"), LICENSE)
                + row(tr("Código-fonte:"), REPO)
                + "</table>"
                + "<br><p><i>" + tr("Este plugin é software livre: você pode redistribuí-lo e/ou modificá-lo "
                        + "nos termos da GNU GPL v2 ou posterior. Ele é distribuído sem nenhuma garantia.")
                + "</i></p>"
                + "<p><i>" + tr("Os dados baixados são do OpenStreetMap, licenciados sob a ODbL, "
                        + "© colaboradores do OpenStreetMap.") + "</i></p>"
                + "</body></html>";

        JOptionPane.showMessageDialog(parent, new JLabel(html),
                tr("Sobre — NextGIS Overpass"), JOptionPane.INFORMATION_MESSAGE);
    }

    private static String row(String label, String value) {
        return "<tr><td><b>" + label + "</b></td><td>" + value + "</td></tr>";
    }
}
