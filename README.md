# NextGISOverpass — plugin para o JOSM

Plugin para o [JOSM](https://josm.openstreetmap.de/) que faz consultas **Overpass** usando o servidor da **NextGIS** (`overpass.nextgis.com`) com a **sua própria chave de API**.

O servidor público do Overpass costuma ficar lento ou recusar consultas quando está sobrecarregado. Com uma conta na NextGIS você tem um endereço Overpass exclusivo, e o plugin usa esse endereço para baixar os dados direto no JOSM.

---

## O que o plugin faz

- Tem um campo de configuração para cada usuário informar a **própria chave de API da NextGIS**. A chave fica salva nas preferências do JOSM e **não** está no código do plugin.
- Monta o endereço da API no formato `https://overpass.nextgis.com/my-SUACHAVE/api/`.
- Envia consultas Overpass (Overpass QL) para o servidor da NextGIS.
- Carrega o resultado no JOSM para você editar normalmente.

---

## 1. Criar a conta na NextGIS e pegar sua chave

1. Acesse **<https://nextgis.com/>** e crie sua conta.
2. Depois de entrar, localize o serviço **Overpass** e copie a sua chave (o identificador que aparece no endereço da sua API).

Este vídeo mostra o passo a passo para criar a conta:

[![Como criar conta na NextGIS](https://img.youtube.com/vi/0JuvSxDsJKU/0.jpg)](https://www.youtube.com/watch?v=0JuvSxDsJKU&t=321s)

▶️ <https://www.youtube.com/watch?v=0JuvSxDsJKU&t=321s>

### Formato do endereço da API

```
https://overpass.nextgis.com/my-SUACHAVE/api/
```

Troque `SUACHAVE` pela sua chave. Exemplo: se a sua chave for `abc123`, o endereço fica:

```
https://overpass.nextgis.com/my-abc123/api/
```

> ⚠️ **Não compartilhe a sua chave.** Ela é pessoal e está ligada à sua conta na NextGIS. Não publique a chave em prints, vídeos, issues ou commits.

---

## 2. Instalar o plugin

1. Baixe o arquivo `NextGISOverpass.jar` na página de **[Releases](https://github.com/mapaslivre/NextGISOverpass/releases)**.
2. Copie o `.jar` para a pasta de plugins do JOSM:

| Sistema | Pasta |
|---|---|
| Linux | `~/.local/share/JOSM/plugins/` |
| Windows | `%APPDATA%\JOSM\plugins\` |
| macOS | `~/Library/JOSM/plugins/` |

3. Abra o JOSM, vá em **Editar → Preferências → Plugins**, procure por **NextGISOverpass**, marque o plugin e clique em **OK**.
4. Reinicie o JOSM.

---

## 3. Configurar e usar

O plugin adiciona dois itens no menu **Mais ferramentas** (*More tools*) do JOSM:

| Item do menu | Para que serve |
|---|---|
| **NextGIS Overpass: configurar chave da API...** | Cole a sua chave (ou o endereço completo `https://overpass.nextgis.com/my-SUACHAVE/api/`). O botão **Testar conexão** confere se a chave funciona. |
| **NextGIS Overpass: consulta...** | Abre a janela de consulta. Escreva uma consulta Overpass ou escolha um dos exemplos e clique em **Executar**. |

Passo a passo:

1. Vá em **Mais ferramentas → NextGIS Overpass: configurar chave da API...**, cole a sua chave, clique em **Testar conexão** e depois em **OK**.
2. Aproxime o mapa da área que você quer consultar.
3. Vá em **Mais ferramentas → NextGIS Overpass: consulta...**.
4. Escreva a consulta ou escolha um exemplo na lista (escolas, vias sem nome, endereços, postes, bairros de uma cidade).
5. Marque **Baixar em nova camada** se quiser os dados em uma camada separada.
6. Clique em **Executar**. Os dados aparecem no JOSM, numa camada chamada **NextGIS Overpass**.

Se a chave ainda não estiver configurada, a janela da chave abre sozinha na primeira consulta.

### Atalhos que funcionam na consulta

| Atalho | O que faz |
|---|---|
| `{{bbox}}` | Área visível no mapa do JOSM |
| `{{center}}` | Centro da área visível |
| `{{geocodeArea:Recife, Pernambuco}}` | Área de uma cidade/estado (buscada no Nominatim) |

Exemplo de consulta (todas as escolas dentro da área visível):

```
[out:xml][timeout:90];
(
  nwr["amenity"="school"]({{bbox}});
);
out meta;
>;
out meta qt;
```

> Use `out meta` para que os objetos venham com versão e autor. Sem isso o JOSM não consegue enviar edições desses objetos.

---

## Compilar a partir do código

Requisitos: **JDK 11 ou mais novo** e `curl`. No Ubuntu/Debian:

```bash
sudo apt install openjdk-17-jdk curl
```

Para compilar:

```bash
./build.sh
```

O script baixa o `josm-tested.jar` para a pasta `lib/` (só na primeira vez), compila o código e gera **`dist/NextGISOverpass.jar`**. Para definir a versão:

```bash
VERSION=1.0.1 ./build.sh
```

### Estrutura do projeto

```
NextGISOverpass/
├── build.sh                 # script de compilação
├── images/                  # ícone do plugin
├── src/org/mapaslivre/josm/nextgisoverpass/
│   ├── NextGISOverpassPlugin.java   # classe principal (adiciona os menus)
│   ├── NextGISQueryAction.java      # janela de consulta e download
│   ├── ConfigureKeyAction.java      # janela da chave + teste de conexão
│   └── NextGISConfig.java           # preferências e montagem do endereço da API
├── LICENSE
└── README.md
```

---

## Licença

Este plugin é software livre, distribuído sob a **[GNU General Public License v2](LICENSE) ou posterior** (GPL-2.0-or-later), a mesma licença do JOSM.

Copyright © 2026 Raphael de Assis.

### O que a GPL v2 permite

Qualquer pessoa pode:

- ✅ **usar** o plugin para qualquer finalidade, inclusive comercial;
- ✅ **estudar e modificar** o código;
- ✅ **copiar e distribuir** o plugin, original ou modificado.

### O que a GPL v2 exige

- 🔓 Quem distribuir o plugin, original ou modificado, deve **disponibilizar também o código-fonte**.
- 🔁 Versões modificadas devem continuar sob a **mesma licença GPL**. Ninguém pode pegar este código e fechá-lo em um software proprietário.
- 📄 Os avisos de copyright e o texto da licença devem ser mantidos.

O software é fornecido **sem garantia** de qualquer tipo. Veja o texto completo no arquivo [LICENSE](LICENSE).

### A GPL v2 é compatível com o OpenStreetMap e o JOSM?

Sim.

- **JOSM:** o JOSM é distribuído sob a GPL v2 ou posterior, então o plugin usa a mesma licença do programa principal, como a maioria dos plugins JOSM.
- **Dados do OpenStreetMap:** a licença do plugin vale só para o **código**. Os **dados** que você baixa com o plugin continuam sob a **[ODbL](https://opendatacommons.org/licenses/odbl/)** (Open Database License), © colaboradores do OpenStreetMap. Qualquer uso dos dados deve seguir a ODbL e as regras de [atribuição do OSM](https://www.openstreetmap.org/copyright).

---

## Contribuir

Sugestões, erros e melhorias são bem-vindos pelas [Issues](https://github.com/mapaslivre/NextGISOverpass/issues) e Pull Requests.

---

## Desenvolvedor

- **Raphael de Assis** — <raphael@umbraosm.com.br>
- **ID OSM:** [raphaelmirc](https://www.openstreetmap.org/user/raphaelmirc)
- **Licença:** GPL v2 ou posterior (como o JOSM)
- [MapasLivre](https://github.com/mapaslivre) / UMBRAOSM
