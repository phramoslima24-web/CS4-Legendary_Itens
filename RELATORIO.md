# Versão 1.1.0

**Não compilada nem testada no jogo.** O primeiro build é o do GitHub Actions.

- Escudo: 10 de dano fixo (antes o dano sônico virava 6 no Fácil e 15 no Difícil contra jogadores).
- Lampião: item na mão também fica invisível (novo mixin `ItemInHandLayerMixin`).
- Visuais: casco de tartaruga, cabeça do dragão, espada de ouro, picareta de ferro, botas de diamante. Os poderes não mudaram.
- Espada: ícone do Mau Presságio visível.
- Tridente: Lealdade III.
- Poção: nuvem no chão por 6 s.
- Comando `/cs4 atributs:...`.


# Portado para Minecraft 26.3

O mod estava configurado para o 26.4 e foi voltado para o **26.3**.

- `gradle.properties`: `minecraft_version=26.3` e `fabric_api_version=0.169.4+26.3`.
- `fabric.mod.json`: dependência `minecraft` agora é `~26.3`.
- Comentário enganoso em `LegendaryCommand` corrigido (o formato de `requires(Commands.hasPermission(...))` usado aqui é o do 26.1–26.3).
- Nenhuma mudança de lógica: o código não usa APIs exclusivas do 26.4 (comandos com argumentos, registros de cliente, fluidos, sons por bloco).

**Ainda não compilado nem testado no jogo.** O primeiro build é o do GitHub Actions.
