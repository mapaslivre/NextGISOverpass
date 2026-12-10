// SPDX-License-Identifier: GPL-2.0-or-later
// Copyright (C) 2026 Raphael de Assis <raphael@umbraosm.com.br>
// Plugin NextGISOverpass para o JOSM. Veja o arquivo LICENSE.
package org.mapaslivre.josm.nextgisoverpass;

import org.openstreetmap.josm.spi.preferences.Config;

/**
 * Preferências do plugin: chave da API da NextGIS, última consulta e opções.
 * A chave fica salva nas preferências do JOSM do próprio usuário, nunca no código.
 */
final class NextGISConfig {

    static final String PREF_KEY = "nextgisoverpass.apikey";
    static final String PREF_QUERY = "nextgisoverpass.lastquery";
    static final String PREF_NEW_LAYER = "nextgisoverpass.newlayer";

    private static final String BASE_URL = "https://overpass.nextgis.com/my-";

    private NextGISConfig() {
        // classe utilitária
    }

    static String getKey() {
        return Config.getPref().get(PREF_KEY, "").trim();
    }

    static void setKey(String input) {
        Config.getPref().put(PREF_KEY, normalizeKey(input));
    }

    static boolean hasKey() {
        return !getKey().isEmpty();
    }

    /** Endereço da API no formato https://overpass.nextgis.com/my-SUACHAVE/api/ */
    static String serverUrl(String key) {
        return BASE_URL + key + "/api/";
    }

    static String serverUrl() {
        return serverUrl(getKey());
    }

    /**
     * Aceita a chave pura ("abc123"), com prefixo ("my-abc123")
     * ou o endereço completo ("https://overpass.nextgis.com/my-abc123/api/").
     */
    static String normalizeKey(String input) {
        if (input == null) {
            return "";
        }
        String s = input.trim();
        int i = s.indexOf("/my-");
        if (i >= 0) {
            s = s.substring(i + 4);
            int slash = s.indexOf('/');
            if (slash >= 0) {
                s = s.substring(0, slash);
            }
        } else if (s.startsWith("my-")) {
            s = s.substring(3);
        }
        return s.trim();
    }

    /** Mostra só o final da chave, para não expor a chave em telas e prints. */
    static String mask(String key) {
        if (key == null || key.isEmpty()) {
            return "(não configurada)";
        }
        if (key.length() <= 4) {
            return "••••";
        }
        return "••••" + key.substring(key.length() - 4);
    }
}
