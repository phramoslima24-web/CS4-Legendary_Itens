# CS4 Legendary Items

Mod de fã (não oficial) para **Minecraft Java 26.3** com **Fabric**, inspirado na Creative Squad 4.

> **Estado atual:** o código ainda **não foi compilado nem testado no jogo**. O primeiro build é o do GitHub Actions.

## Versões

| Componente | Versão |
|---|---|
| Minecraft | 26.3 |
| Java | 25 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.169.4+26.3 |
| Fabric Loom | 1.19-SNAPSHOT |
| Gradle | 9.8.0 |

Para jogar são necessários o Fabric Loader e o **Fabric API**, no servidor e em cada cliente. Nenhum outro mod é usado.

## Itens e habilidades (versão 1.3.0, iguais ao plugin)
- Escudo: rajada de 12 blocos, 10 corações, recarga 5 s.
- Lampião (qualquer mão): invisibilidade; esconde armadura, élitros, cabeça e itens das duas mãos. O inventário não muda.
- Gêmeos: +5 corações, respiração aquática e ligação mortal entre quem usa os capacetes.
- Dragão: bola que deixa nuvem de dano (raio 4, 5 s), recarga 10 s. Soltar com Q também dispara.
- Poção: nuvem de cegueira (raio 3, 5 s), recarga 3 s.
- Tridente: Cansaço de Mineração III por 8 s no arremesso, Lealdade III.
- Espada, Pena e Batata: efeito só na mão principal. Espada tem Repulsão X.
- Picareta: Eficiência XX e Fortuna X. Bota: Velocidade V.

Diferença do plugin: as nuvens não afetam quem lançou.

Comando: `/cs4 give <item|all> [jogador]` (operador).

## Visual
Não há nenhuma imagem no mod. Os arquivos em `assets/cs4legendary/items/` apontam para os modelos do próprio jogo:
escudo, Lampião das Almas, capacete de casco de tartaruga, cabeça do dragão, espada de ouro, picareta de ferro,
botas de diamante, tridente, poção arremessável, batata e pena.

## Caixa inicial
Ao entrar em um mundo (novo ou já existente), cada jogador recebe uma vez uma caixa de shulker preta com os 12 itens lendários. Com o inventário cheio, a entrega fica para a próxima entrada.

## Comando /cs4
Segure um item (só 1) na mão principal e use, por exemplo, `/cs4 atributs:Escudo_Lendario`.
O nome e a aparência do item continuam os mesmos. Exige permissão de operador (cheats ligados).

Opções: `Escudo_Lendario`, `Lampiao_Lendario`, `Capacete_Gemeo_1`, `Capacete_Gemeo_2`, `Dragao_Lendario`,
`Espada_Do_Cacador`, `Tridente_Lendario`, `Pocao_Lendaria`, `Batata_Do_Bobo`, `Pena_Lendaria`,
`Picareta_Lendaria`, `Bota_Lendaria`.

Limites: arremesso e Lealdade do tridente só funcionam num tridente de verdade; em outro item, o poder vale no golpe.
Itens iguais dividem a mesma recarga.

## Colocar no GitHub

1. Crie um repositório vazio em github.com.
2. Extraia o ZIP e, dentro da pasta `cs4-legendary-items`, execute:

```bash
git init
git add .
git update-index --chmod=+x gradlew
git commit -m "CS4 Legendary Items"
git branch -M main
git remote add origin https://github.com/SEU_USUARIO/SEU_REPOSITORIO.git
git push -u origin main
```

Se enviar pelo site, confira se a pasta oculta `.github` foi junto. Se não foi, use **Add file → Create new file**, nomeie `.github/workflows/build.yml` e cole o conteúdo.

## Compilar com GitHub Actions

1. O workflow **build** roda sozinho a cada push. Para rodar à mão: aba **Actions → build → Run workflow**.
2. Quando ficar verde, abra a execução e baixe o artefato **cs4-legendary-items** (um ZIP).
3. Dentro dele, use `cs4-legendary-items-1.1.0.jar` na pasta `mods`. Ignore o que termina em `-sources.jar`.

Se ficar vermelho, abra o passo **Compilar** e copie as linhas com `error:`.

Compilação local (com JDK 25): `./gradlew build` → `build/libs/`.

## Roteiro de teste no jogo
1. O jogo abre e a aba criativa mostra os 12 itens com a textura vanilla e descrição.
2. Cada habilidade no sobrevivência, com um segundo jogador ou mobs.
3. Lampião visto por **outro** jogador: armadura escondida, élitros e cabeça visíveis.
4. Tridente: golpe e arremesso aplicam o efeito; a rajada do escudo com o tridente na mão não aplica.
   Solte o Dragão, afaste-se até o chunk descarregar e volte: ele não deve disparar de novo.
5. Capacete: vestir e tirar várias vezes; a vida máxima volta a 20.
6. Soltar um item na lava (sobrevive) e num cacto (é destruído).
7. Recarga continua após sair e voltar ao servidor.

## Estrutura
```
src/main/java/br/cs4legendary/   item/ ability/ effect/ mixin/
src/client/java/                 esconde a armadura (Lampião)
src/main/resources/              definições de itens, traduções, tags
```
