# Relatório de alterações — comandos de geração automática

## Alterações realizadas
- Adicionado `/cs4give <item>` para entregar ao próprio jogador o item CS4 pronto.
- Adicionado `/cs4give <item> <alvos>` para entregar a jogadores selecionados, incluindo `@a`.
- Os itens gerados usam os itens vanilla pedidos e recebem a marca interna CS4, de modo que os efeitos existentes reconhecem os poderes.
- Escudo gerado como escudo normal, sem banner.
- Picareta de ferro, botas de diamante, capacetes de tartaruga, lampião das almas, espada de ouro, cabeça de dragão, poção arremessável colorida, pena, batata e tridente.
- Os capacetes 1 e 2 têm a mesma aparência e nomes, mas identificadores de poder distintos.
- Brilho conforme os comandos fornecidos: todos com brilho, exceto botas e capacetes.
- Inquebrável conforme os comandos fornecidos: botas e capacetes não recebem esse componente; os demais recebem.
- Atualizado o README com os comandos, aparência e regra de brilho.
- Mantido o comando manual `/iten CS4:...` como alternativa.

## Compilação
**Não confirmada.** A tentativa de executar `./gradlew build --no-daemon` não chegou à compilação: o ambiente tem Java 21 (o projeto exige Java 25) e não conseguiu resolver `services.gradle.org` por falta de conexão DNS. O build deve ser confirmado no GitHub Actions com Java 25.

## Observações
- A cor da poção é aplicada com o componente de conteúdo de poção vanilla.
- Os itens guardam o tipo lendário no componente de dados personalizados da própria pilha, para que os efeitos continuem após mover, guardar ou transferir o item.
