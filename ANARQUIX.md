# Canvas — cópia da Anarquix (Paper 1.21.10)

Cópia de [Chubbyduck1/Canvas](https://github.com/Chubbyduck1/Canvas) (licença MIT, ver `LICENSE`) adaptada ao
servidor Anarquix Rankup, que corre Paper **1.21.10** com Java 21 (os jogadores entram com clientes 1.21.10 a 26.x
pelo ViaVersion).

Ramo `anarquix-1.21.10` (o `main` acompanha o original). O que muda em relação ao original:
- `gradle.properties`: `paperVersion=1.21.10-R0.1-SNAPSHOT`, `adventureVersion=4.25.0`;
- `build.gradle.kts`: `options.release.set(21)`;
- `AssetRegistrar`: `_ ->` (Java 22+) passa a `ignored ->`;
- `plugin.yml` (canvas-paper e kitchensink): `api-version: '1.21.10'`;
- `config.yml`: `metrics: false` por omissão;
- `gradle.properties`: `org.gradle.parallel=false` (pouca RAM no servidor);
- letras com acento (`AccentedFont`, tabela do `accented.png` do jogo) nas fontes de texto da Canvas: sem isto o
  texto em português (ç, á, õ) caía na fonte normal, presa à grelha de 9 px, e desalinhava;
- skin `anarquix` (`AnarquixSkins`) para os temas cujo id começa por "anarquix": cantos arredondados, contorno fino,
  relevo de píxel, cantos em escada (design «Minecraft arrumado»). Os outros temas ficam com o OreUI;
- `CanvasApi.registerFontReach(font, px)`: fontes próprias mais altas que uma linha (ícones de 16 px, títulos) dizem até onde descem, e o compilador põe por baixo delas o que as linhas seguintes pintam (antes tapava-as);
- símbolos da fonte do jogo (`NonLatinFont`: · • ● → ★ ✔ … « »...) nas fontes de texto da Canvas, como os acentos: um só destes caracteres punha a linha na fonte normal, presa à grelha de 9 px, e o texto encavalitava-se no de baixo;
- `Flex`: numa linha que não cabe, os filhos medem-se já encolhidos (o texto que parte em mais linhas reserva a altura certa) e nunca ficam mais altos do que a linha; `Text` corta com "…" o que já não cabe, em vez de pintar por cima do que está por baixo;
- `DisplayFont`: letra grossa de píxel desenhada por nós (títulos, botões, etiquetas), em dois tamanhos, nas fontes `canvas:d<dy>` e `canvas:e<dy>`;
- `PaintContext.pixels`: linha de 1 px numa cor (caras ampliadas); peças até 36 px de altura (`MAX_DY`), sem as linhas do meio ficarem tapadas;
- `Panel.Builder.style(Panel.Style)` (coluna, cartão, cartão atual/próximo/apagado, poço, etiquetas) e
  `Button.Builder.danger(true)` (botão vermelho).

Compilar (precisa de JDK 21+): `./gradlew :canvas-paper:shadowJar` → `canvas-paper/build/libs/Canvas-*.jar`.
Nos plugins Anarquix (Maven): JitPack, `com.github.Anarquix.Canvas:canvas-paper:<tag>` (scope `provided`), e
`depend: [Canvas]` no `plugin.yml`.

Para acompanhar o original: `git fetch upstream && git merge upstream/main` neste ramo, compilar e testar.
