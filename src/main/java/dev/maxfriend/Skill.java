package dev.maxfriend;

public enum Skill {
    WOOD("Деревянные инструменты", "Берёт деревянные инструменты", 0, -1),
    BETTER("Лучшие инструменты", "Берёт каменные, железные и выше", 0, 0),
    FIGHT("Бой", "Берёт меч и дерётся с мобами", 1, -1),
    STRONG("Сильный удар", "Больше урона", 1, 2),
    MINE("Шахта", "С киркой копает уголь и железо рядом", 2, 0),
    CRAFT("Крафт", "Дай бревно, получишь 4 доски", 3, -1);

    public final String title, hint;
    public final int tab, parent;

    Skill(String title, String hint, int tab, int parent) {
        this.title = title; this.hint = hint; this.tab = tab; this.parent = parent;
    }
}
