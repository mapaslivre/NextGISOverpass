// SPDX-License-Identifier: GPL-2.0-or-later
// Copyright (C) 2026 Raphael de Assis <raphael@umbraosm.com.br>
// Plugin NextGISOverpass para o JOSM. Veja o arquivo LICENSE.
package org.mapaslivre.josm.nextgisoverpass;

import static org.openstreetmap.josm.tools.I18n.tr;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.concurrent.Future;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import org.openstreetmap.josm.actions.JosmAction;
import org.openstreetmap.josm.actions.downloadtasks.DownloadOsmTask;
import org.openstreetmap.josm.actions.downloadtasks.PostDownloadHandler;
import org.openstreetmap.josm.data.Bounds;
import org.openstreetmap.josm.gui.MainApplication;
import org.openstreetmap.josm.actions.downloadtasks.DownloadParams;
import org.openstreetmap.josm.io.OverpassDownloadReader;
import org.openstreetmap.josm.spi.preferences.Config;
import org.openstreetmap.josm.tools.Shortcut;

/**
 * Janela de consulta: o usuário escreve uma consulta Overpass QL,
 * que é enviada ao servidor da NextGIS e carregada no JOSM.
 */
public class NextGISQueryAction extends JosmAction {

    /** Exemplos prontos para o usuário escolher. */
    private static final String[][] EXAMPLES = {
        {tr("Escolas na área visível"),
            "[out:xml][timeout:90];\n(\n  nwr[\"amenity\"=\"school\"]({{bbox}});\n);\nout meta;\n>;\nout meta qt;"},
        {tr("Vias sem nome na área visível"),
            "[out:xml][timeout:90];\n(\n  way[\"highway\"~\"^(residential|tertiary|secondary|primary|unclassified|living_street)$\"][!\"name\"]({{bbox}});\n);\nout meta;\n>;\nout meta qt;"},
        {tr("Endereços (número) na área visível"),
            "[out:xml][timeout:90];\n(\n  nwr[\"addr:housenumber\"]({{bbox}});\n);\nout meta;\n>;\nout meta qt;"},
        {tr("Postos de saúde na área visível"),
            "[out:xml][timeout:90];\n(\n  nwr[\"amenity\"=\"clinic\"]({{bbox}});\n  nwr[\"healthcare\"~\"^(clinic|centre)$\"]({{bbox}});\n);\nout meta;\n>;\nout meta qt;"},
        {tr("Bairros de uma cidade (troque Recife)"),
            "[out:xml][timeout:180];\n{{geocodeArea:Recife, Pernambuco}}->.a;\n(\n  nwr[\"place\"~\"^(suburb|neighbourhood|quarter)$\"](area.a);\n  relation[\"boundary\"=\"administrative\"][\"admin_level\"=\"10\"](area.a);\n);\nout meta;\n>;\nout meta qt;"},
    };

    public NextGISQueryAction() {
        super(tr("Consulta Overpass..."), (String) null,
                tr("Fazer uma consulta Overpass no servidor da NextGIS"),
                Shortcut.registerShortcut("tools:nextgisoverpass_query",
                        tr("NextGIS Overpass: consulta"),
                        KeyEvent.CHAR_UNDEFINED, Shortcut.NONE),
                false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!NextGISConfig.hasKey() && !ConfigureKeyAction.showDialog()) {
            return;
        }

        JTextArea area = new JTextArea(Config.getPref().get(NextGISConfig.PREF_QUERY, EXAMPLES[0][1]), 16, 70);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(640, 300));

        String[] names = new String[EXAMPLES.length + 1];
        names[0] = tr("— Exemplos —");
        for (int i = 0; i < EXAMPLES.length; i++) {
            names[i + 1] = EXAMPLES[i][0];
        }
        JComboBox<String> examples = new JComboBox<>(names);
        examples.addActionListener(ev -> {
            int idx = examples.getSelectedIndex();
            if (idx > 0) {
                area.setText(EXAMPLES[idx - 1][1]);
                area.setCaretPosition(0);
            }
        });

        JCheckBox newLayer = new JCheckBox(tr("Baixar em nova camada"),
                Config.getPref().getBoolean(NextGISConfig.PREF_NEW_LAYER, true));

        JButton about = new JButton(tr("Sobre"));
        about.setToolTipText(tr("Desenvolvedor, contato e licença do plugin"));
        about.addActionListener(ev -> AboutDialog.show(about));

        JPanel top = new JPanel(new BorderLayout());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.add(examples);
        left.add(newLayer);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(about);
        top.add(left, BorderLayout.CENTER);
        top.add(right, BorderLayout.EAST);

        JLabel info = new JLabel("<html>"
                + tr("Servidor: overpass.nextgis.com — chave {0}", NextGISConfig.mask(NextGISConfig.getKey()))
                // As chaves {{ }} ficam fora do tr(), porque o tr() usa MessageFormat
                + "<br>" + tr("Use {0} para a área visível do mapa e {1} para uma cidade.",
                        "<code>{{bbox}}</code>", "<code>{{geocodeArea:Cidade}}</code>")
                + "<br>" + tr("Use <code>out meta</code> para poder editar e enviar os dados.")
                + "</html>");

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(info, BorderLayout.SOUTH);

        Object[] options = {tr("Executar"), tr("Cancelar")};
        int result = JOptionPane.showOptionDialog(MainApplication.getMainFrame(), panel,
                tr("Consulta Overpass — NextGIS"), JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (result != 0) {
            return;
        }

        String query = area.getText().trim();
        if (query.isEmpty()) {
            return;
        }
        Config.getPref().put(NextGISConfig.PREF_QUERY, query);
        Config.getPref().putBoolean(NextGISConfig.PREF_NEW_LAYER, newLayer.isSelected());

        Bounds bounds;
        if (MainApplication.isDisplayingMapView()) {
            bounds = MainApplication.getMap().mapView.getRealBounds();
        } else if (query.contains("{{bbox}}") || query.contains("{{center}}")) {
            JOptionPane.showMessageDialog(MainApplication.getMainFrame(),
                    tr("A consulta usa {0}, mas não há mapa aberto.\n"
                            + "Abra ou baixe uma área primeiro, ou use {1}.",
                            "{{bbox}}", "{{geocodeArea:Cidade}}"),
                    tr("Consulta Overpass — NextGIS"), JOptionPane.WARNING_MESSAGE);
            return;
        } else {
            bounds = new Bounds(-90, -180, 90, 180);
        }

        OverpassDownloadReader reader = new OverpassDownloadReader(bounds, NextGISConfig.serverUrl(), query);
        DownloadParams params = new DownloadParams()
                .withNewLayer(newLayer.isSelected())
                .withLayerName(tr("NextGIS Overpass"));
        DownloadOsmTask task = new DownloadOsmTask();
        Future<?> future = task.download(reader, params, bounds, null);
        MainApplication.worker.submit(new PostDownloadHandler(task, future));
    }
}
