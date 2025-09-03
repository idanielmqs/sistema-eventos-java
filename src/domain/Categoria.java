package domain;

public enum Categoria {
    FESTA, SHOW, ESPORTE, TEATRO, FEIRA, OUTROS;

    public static Categoria fromInt(int opcao) {
        return switch (opcao) {
            case 1 -> FESTA;
            case 2 -> SHOW;
            case 3 -> ESPORTE;
            case 4 -> TEATRO;
            case 5 -> FEIRA;
            default -> OUTROS;
        };
    }

    public static void imprimirMenu() {
        System.out.println("Categorias:");
        System.out.println("1) FESTA  2) SHOW  3) ESPORTE  4) TEATRO  5) FEIRA  6) OUTROS");
    }
}
