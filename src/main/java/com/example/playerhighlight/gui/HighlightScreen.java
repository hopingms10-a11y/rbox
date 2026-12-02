package com.example.playerhighlight.gui;

import com.example.playerhighlight.HighlightConfig;
import com.example.playerhighlight.HighlightConfig.Kind;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Simple menu: toggle, name box, "Add Enemy" / "Add Friend" and two lists with remove buttons. */
public class HighlightScreen extends Screen {
    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final int ROW_H = 22;
    private static final int COL_W = 140;

    private String typed = "";
    private String message = "";
    private int messageColor = 0xFFFFFFFF;
    private int enemyPage = 0;
    private int friendPage = 0;

    // positions used while rendering the lists
    private int leftX, rightX, listY, rowsPerPage;

    public HighlightScreen() {
        super(Text.literal("Player Highlight"));
    }

    @Override
    protected void init() {
        buildWidgets();
    }

    private HighlightConfig cfg() {
        return HighlightConfig.INSTANCE;
    }

    private void buildWidgets() {
        this.clearChildren();

        int cx = this.width / 2;
        leftX = cx - COL_W - 5;
        rightX = cx + 5;
        listY = 130;
        rowsPerPage = Math.max(1, Math.min(8, (this.height - listY - 60) / ROW_H));

        // ON / OFF toggle
        boolean on = cfg().enabled;
        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Mod: " + (on ? "ON" : "OFF")).formatted(on ? Formatting.GREEN : Formatting.RED),
                        b -> {
                            cfg().enabled = !cfg().enabled;
                            cfg().save();
                            buildWidgets();
                        })
                .dimensions(cx - 60, 28, 120, 20).build());

        // name box
        TextFieldWidget field = new TextFieldWidget(this.textRenderer, cx - 100, 70, 200, 20, Text.literal("Player name"));
        field.setMaxLength(16);
        field.setText(typed);
        field.setChangedListener(s -> typed = s);
        this.addDrawableChild(field);
        this.setInitialFocus(field);

        // Add Enemy / Add Friend
        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Add Enemy").formatted(Formatting.RED), b -> addName(Kind.ENEMY))
                .dimensions(cx - 100, 96, 98, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Add Friend").formatted(Formatting.GRAY), b -> addName(Kind.FRIEND))
                .dimensions(cx + 2, 96, 98, 20).build());

        // lists
        buildList(Kind.ENEMY, leftX);
        buildList(Kind.FRIEND, rightX);

        // Done
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> this.close())
                .dimensions(cx - 50, this.height - 28, 100, 20).build());
    }

    private void buildList(Kind kind, int x) {
        List<String> names = new ArrayList<>(cfg().get(kind));
        int page = kind == Kind.ENEMY ? enemyPage : friendPage;
        int pages = Math.max(1, (names.size() + rowsPerPage - 1) / rowsPerPage);
        if (page >= pages) {
            page = pages - 1;
            if (kind == Kind.ENEMY) enemyPage = page; else friendPage = page;
        }

        int from = page * rowsPerPage;
        int to = Math.min(names.size(), from + rowsPerPage);
        for (int i = from; i < to; i++) {
            String name = names.get(i);
            int y = listY + (i - from) * ROW_H;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("X").formatted(Formatting.RED), b -> {
                        cfg().remove(kind, name);
                        message = name + " removed";
                        messageColor = 0xFFFFFF55;
                        buildWidgets();
                    })
                    .dimensions(x + COL_W - 20, y, 20, 20).build());
        }

        if (pages > 1) {
            int y = listY + rowsPerPage * ROW_H + 2;
            int curPage = page;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
                        setPage(kind, curPage - 1);
                        buildWidgets();
                    })
                    .dimensions(x, y, 20, 20).build()).active = curPage > 0;
            this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
                        setPage(kind, curPage + 1);
                        buildWidgets();
                    })
                    .dimensions(x + COL_W - 20, y, 20, 20).build()).active = curPage < pages - 1;
        }
    }

    private void setPage(Kind kind, int page) {
        if (kind == Kind.ENEMY) enemyPage = Math.max(0, page); else friendPage = Math.max(0, page);
    }

    private void addName(Kind kind) {
        String name = typed.trim();
        if (!VALID_NAME.matcher(name).matches()) {
            message = "Enter a valid player name (letters, numbers, _ ; max 16)";
            messageColor = 0xFFFF5555;
            buildWidgets();
            return;
        }
        boolean added = cfg().add(kind, name);
        String label = kind == Kind.ENEMY ? "Enemy" : "Friend";
        message = added ? name + " added to " + label + " list" : name + " is already in " + label + " list";
        messageColor = added ? 0xFF55FF55 : 0xFFFFFF55;
        typed = "";
        buildWidgets();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        centered(context, this.title, cx, 12, 0xFFFFFFFF);
        centered(context, Text.literal("Player name:"), cx, 58, 0xFFAAAAAA);
        if (!message.isEmpty()) {
            centered(context, Text.literal(message), cx, 120 - 2, messageColor);
        }

        drawListLabels(context, Kind.ENEMY, leftX, "Enemies", 0xFFFF5555, enemyPage);
        drawListLabels(context, Kind.FRIEND, rightX, "Friends", 0xFFAAAAAA, friendPage);
    }

    private void drawListLabels(DrawContext context, Kind kind, int x, String title, int color, int page) {
        List<String> names = new ArrayList<>(cfg().get(kind));
        context.drawTextWithShadow(this.textRenderer, Text.literal(title + " (" + names.size() + ")"), x, listY - 12, color);

        int from = page * rowsPerPage;
        int to = Math.min(names.size(), from + rowsPerPage);
        for (int i = from; i < to; i++) {
            int y = listY + (i - from) * ROW_H;
            context.drawTextWithShadow(this.textRenderer, Text.literal(names.get(i)), x + 4, y + 6, color);
        }
    }

    private void centered(DrawContext context, Text text, int centerX, int y, int color) {
        int w = this.textRenderer.getWidth(text);
        context.drawTextWithShadow(this.textRenderer, text, centerX - w / 2, y, color);
    }
}
