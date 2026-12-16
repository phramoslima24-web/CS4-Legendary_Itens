# CS4 Legendary Items

Mod de fã (não oficial) para **Minecraft Java 26.4** com **Fabric**, inspirado na Creative Squad 4.

> **Estado atual:** o código ainda **não foi compilado nem testado no jogo**. O primeiro build é o do GitHub Actions.

## Versões

| Componente | Versão |
|---|---|
| Minecraft | 26.4 |
| Java | 25 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.169.4+26.4 |
| Fabric Loom | 1.19-SNAPSHOT |
| Gradle | 9.8.0 |

Para jogar são necessários o Fabric Loader e o **Fabric API**, no servidor e em cada cliente. Nenhum outro mod é usado.

## Itens e habilidades

Todos ficam na aba criativa **Itens Lendários CS4**. Comando: `/give @s cs4legendary:<id>`.

| Item (id) | Como funciona |
|---|---|
| Escudo Lendário (`escudo_lendario`) | Clique direito: rajada sônica de 15 blocos, 10 de dano (5 corações), empurrão, atravessa paredes. Recarga 5 s. Não bloqueia ataques. |
| Lampião Lendário (`lampiao_lendario`) | Em qualquer mão: invisibilidade sem partículas; a armadura também some. Élitros, cabeças, sons e o item na mão continuam visíveis. |
| Capacete Lendário do Gêmeo I (`capacete_gemeo_1`) | Na cabeça: +5 corações e respiração aquática. Armadura 3. |
| Capacete Lendário do Gêmeo II (`capacete_gemeo_2`) | Igual ao primeiro, com o mesmo visual. A vida não é compartilhada. |
| Dragão Lendário (`dragao_lendario`) | Clique direito, ou soltar o item (tecla Q): bafo de 10 blocos na direção da mira, 5 de dano (4 acertos num jogador sem proteção), parado por paredes. Recarga 10 s. Não acerta quem está 1 bloco ou mais abaixo. |
| Espada do Caçador (`espada_do_cacador`) | Em qualquer mão: Mau Presságio com partículas, sem ícone na HUD. Repulsão X. |
| Tridente Lendário (`tridente_lendario`) | Golpe ou arremesso aplica Cansaço de Mineração III por 10 s. |
| Poção Lendária (`pocao_lendaria`) | Arremessa sem gastar; cega por 8 s num raio de 3 blocos, nunca quem lançou. Recarga 3 s. |
| Batata do Bobo (`batata_do_bobo`) | Em qualquer lugar do inventário: Lentidão IV. |
| Pena Lendária (`pena_lendaria`) | Em qualquer mão: Levitação X. |
| Picareta Lendária (`picareta_lendaria`) | Eficiência XX e Fortuna X. |
| Bota Lendária (`bota_lendaria`) | Calçada: Velocidade V. |

### Regras gerais
- A armadura escondida pelo Lampião é calculada em cada cliente: todos os jogadores precisam do mod.
- Nenhum item tem desgaste.
- Caídos no chão, só são destruídos por **cacto** ou pelo **void**, e não somem com o tempo. Comandos (`/clear`, `/kill`) e a lixeira do criativo continuam funcionando. Um tridente **arremessado** no void também se perde.
- Encantamentos são aplicados quando o item entra num inventário.
- Ao largar um item de efeito contínuo, o efeito acaba em até 2 segundos.

### Escolhas de interpretação (ajuste se quiser)
- "Lançar no chão" (Dragão) = soltar o item com Q (ou arrastá-lo para fora do inventário).
- O Lampião não esconde o que está nas mãos.
- Mau Presságio segue as regras do jogo: perto de vila vira presságio de invasão, e em câmara de desafio, presságio de desafio.
- Cansaço de Mineração é o efeito vanilla; em mobs, o efeito visível é principalmente ataque mais lento.
- Dano, alcance e recargas ficam em constantes no topo de cada classe em `ability/` e `item/`.

## Visual
Não há nenhuma imagem no mod. Os arquivos em `assets/cs4legendary/items/` apontam para os modelos do próprio jogo:
escudo, Lampião das Almas, capacete de diamante, ovo do dragão, espada, picareta e botas de netherita,
tridente, poção arremessável, batata e pena.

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
3. Dentro dele, use `cs4-legendary-items-1.0.2.jar` na pasta `mods`. Ignore o que termina em `-sources.jar`.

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

## Comandos para receber os itens lendários

O mod gera os itens automaticamente com o material, nome, estilo, cor, brilho e componentes definidos. Cada item já recebe sua identificação interna CS4 e os poderes correspondentes; não é necessário aplicar `/iten` depois.

Todos os comandos exigem permissão de operador nível 2. Para receber o item você mesmo, use, por exemplo:

```text
/cs4give escudo
/cs4give picareta
/cs4give bota
/cs4give capacete_1
/cs4give capacete_2
/cs4give lampiao
/cs4give espada
/cs4give dragao
/cs4give pocao
/cs4give pena
/cs4give batata
/cs4give tridente
```

Também é possível escolher os jogadores, usando o formato `/cs4give <item> <alvos>`. Exemplo para entregar a todos:

```text
/cs4give escudo @a
/cs4give capacete_1 @a
```

### Aparência gerada

| Comando | Item vanilla usado | Brilho | Inquebrável |
|---|---|---:|---:|
| `escudo` | Escudo normal, sem banner | Sim | Sim |
| `picareta` | Picareta de ferro | Sim | Sim |
| `bota` | Botas de diamante | Não | Não |
| `capacete_1` e `capacete_2` | Capacete de tartaruga | Não | Não |
| `lampiao` | Lampião das almas | Sim | Sim |
| `espada` | Espada de ouro | Sim | Sim |
| `dragao` | Cabeça de dragão | Sim | Sim |
| `pocao` | Poção arremessável com cor `14824567` | Sim | Sim |
| `pena` | Pena | Sim | Sim |
| `batata` | Batata | Sim | Sim |
| `tridente` | Tridente | Sim | Sim |

Os dois capacetes são visualmente iguais, mas mantêm identificações internas distintas para representar cada gêmeo. Os itens gerados conservam seus poderes ao serem movidos, guardados ou entregues a outro jogador. O comando antigo `/iten CS4:Nome_Do_Item` continua disponível para marcar manualmente um item que você já tenha.
