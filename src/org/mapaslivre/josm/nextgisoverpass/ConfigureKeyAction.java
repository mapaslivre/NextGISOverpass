// SPDX-License-Identifier: GPL-2.0-or-later
// Copyright (C) 2026 Raphael de Assis <raphael@umbraosm.com.br>
// Plugin NextGISOverpass para o JOSM. Veja o arquivo LICENSE.
package org.mapaslivre.josm.nextgisoverpass;

import static org.openstreetmap.josm.tools.I18n.tr;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingWorker;

import org.openstreetmap.josm.actions.JosmAction;
import org.openstreetmap.josm.gui.MainApplication;
import org.openstreetmap.josm.tools.HttpClient;
import org.openstreetmap.josm.tools.Logging;
import org.openstreetmap.josm.tools.Shortcut;

/**
 * Janela para o usuário informar e testar a própria chave da API da NextGIS.
 */
public class ConfigureKeyAction extends JosmAction {

    private static final String TEST_QUERY = "[out:json][timeout:25];node(1);out ids;";

    public ConfigureKeyAction() {
        super(tr("NextGIS Overpass: configurar chave da API..."), (String) null,
                tr("Informe a sua chave pessoal do Overpass da NextGIS"),
                Shortcut.registerShortcut("tools:nextgisoverpass_key",
                        tr("NextGIS Overpass: configurar chave"),
                        KeyEvent.CHAR_UNDEFINED, Shortcut.NONE),
                false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        showDialog();
    }

    /**
     * Abre a janela da chave.
     * @return true se, ao final, existe uma chave salva
     */
    static boolean showDialog() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(3, 3, 3, 3);

        panel.add(new JLabel("<html>" + tr("Cole a sua chave da API do Overpass da NextGIS.")
                + "<br>" + tr("Pode colar só a chave ou o endereço completo:")
                + "<br><code>https://overpass.nextgis.com/my-SUACHAVE/api/</code>"
                + "<br>" + tr("Crie a conta em") + " <b>https://nextgis.com/</b></html>"), gc);

        JPasswordField field = new JPasswordField(NextGISConfig.getKey(), 32);
        gc.gridy++;
        panel.add(field, gc);

        char echo = field.getEchoChar();
        JCheckBox show = new JCheckBox(tr("Mostrar chave"));
        show.addActionListener(ev -> field.setEchoChar(show.isSelected() ? (char) 0 : echo));
        gc.gridy++;
        panel.add(show, gc);

        JLabel status = new JLabel(" ");
        JButton test = new JButton(tr("Testar conexão"));
        test.addActionListener(ev -> testConnection(
                NextGISConfig.normalizeKey(new String(field.getPassword())), status, test));
        gc.gridy++;
        panel.add(test, gc);
        gc.gridy++;
        panel.add(status, gc);

        gc.gridy++;
        panel.add(new JLabel("<html><i>" + tr("A chave é pessoal e fica salva só nas preferências do seu JOSM.")
                + "<br>" + tr("Não compartilhe a chave em prints, vídeos ou fóruns.") + "</i></html>"), gc);

        int result = JOptionPane.showConfirmDialog(MainApplication.getMainFrame(), panel,
                tr("Chave da API — NextGIS Overpass"),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            NextGISConfig.setKey(new String(field.getPassword()));
        }
        return NextGISConfig.hasKey();
    }

    private static void testConnection(String key, JLabel status, JButton button) {
        if (key.isEmpty()) {
            status.setText(tr("Informe a chave antes de testar."));
            return;
        }
        button.setEnabled(false);
        status.setText(tr("Testando..."));
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                HttpClient.Response response = null;
                try {
                    String url = NextGISConfig.serverUrl(key) + "interpreter?data="
                            + URLEncoder.encode(TEST_QUERY, StandardCharsets.UTF_8.name());
                    response = HttpClient.create(URI.create(url).toURL()).connect();
                    int code = response.getResponseCode();
                    if (code == 200) {
                        return tr("Conexão OK — a chave funciona.");
                    } else if (code == 401 || code == 403 || code == 404) {
                        return tr("Chave inválida ou sem acesso (HTTP {0}).", code);
                    } else if (code == 429) {
                        return tr("Limite de consultas atingido (HTTP 429). Tente mais tarde.");
                    }
                    return tr("O servidor respondeu HTTP {0}.", code);
                } catch (Exception ex) {
                    Logging.warn(ex);
                    return tr("Erro de conexão: {0}", ex.getMessage());
                } finally {
                    if (response != null) {
                        response.disconnect();
                    }
                }
            }

            @Override
            protected void done() {
                try {
                    status.setText(get());
                } catch (Exception ex) {
                    status.setText(tr("Erro: {0}", ex.getMessage()));
                }
                button.setEnabled(true);
            }
        }.execute();
    }
}
