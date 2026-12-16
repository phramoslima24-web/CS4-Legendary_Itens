# Relatório de revisão: versão 1.0.2

## Compilação
**Não testada.** O ambiente da revisão tem apenas Java 21 e não acessa os repositórios do Fabric e da Mojang.
Foram feitas somente checagens estáticas: sintaxe Java, JSON, registros, traduções, modelos e arquivos de mixin.
Essas checagens **não** verificam se classes e métodos existem no Minecraft 26.4.

## Corrigido
- **Lampião:** o mixin agora só esconde peças que o jogo desenha como armadura. Cabeças de mobs e de jogadores
  e os élitros são devolvidos sem alteração. Pelo que se conhece do jogo, o código anterior já não afetava as
  cabeças (elas são desenhadas por outra camada), mas agora isso não depende dessa premissa.

## Arquivos modificados
- `src/client/java/br/cs4legendary/client/mixin/AvatarRendererMixin.java`
- `gradle.properties` (só a versão do mod: 1.0.2)
- `README.md` (nome do JAR)
- `RELATORIO.md` (novo)

## Revisado sem alteração
- `build.gradle`, `settings.gradle`, `fabric.mod.json`: Loom sem remapeamento (`net.fabricmc.fabric-loom`),
  Fabric Loader e Fabric API como `implementation`, Java 25.
- Gradle Wrapper (9.8.0) e workflow do GitHub Actions.
- 12 itens registrados, com nome e definição de modelo apontando só para modelos `minecraft:`.
- Habilidades, efeitos, recargas e valores.

## Problemas conhecidos e limites
1. Nada foi testado no jogo. Se o mixin não encaixar no 26.4, o jogo fecha na abertura citando `AvatarRendererMixin`.
2. Colegas de equipe que podem ver aliados invisíveis (opção padrão das equipes do Minecraft) veem o corpo translúcido.
3. O item segurado na mão continua visível.
4. Ao largar um item de efeito contínuo, o efeito leva até 2 segundos para acabar.
5. A batata guardada dentro de um saco (bundle) ou shulker não causa Lentidão.
6. Ao reconectar com o capacete, a vida atual pode voltar limitada a 10 corações (o máximo continua 15).
7. O posicionamento do tridente na mão foi deduzido do formato do escudo e precisa de conferência visual.
8. O Fabric API é necessário no servidor e nos clientes, e o mod também (a armadura é escondida em cada cliente).
