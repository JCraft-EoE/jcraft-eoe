package net.arna.jcraft.client.gui.screen;

import lombok.NonNull;
import net.arna.jcraft.JCraft;
import net.arna.jcraft.api.attack.MoveMap;
import net.arna.jcraft.api.attack.enums.MoveClass;
import net.arna.jcraft.api.component.living.CommonStandComponent;
import net.arna.jcraft.api.stand.StandEntity;
import net.arna.jcraft.api.stand.StandType;
import net.arna.jcraft.api.stand.StandTypeUtil;
import net.arna.jcraft.common.config.JServerConfig;
import net.arna.jcraft.common.item.StandDiscItem;
import net.arna.jcraft.common.util.JUtils;
import net.arna.jcraft.platform.JComponentPlatformUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

@Environment(EnvType.CLIENT)
public class MainMenuScreen extends Screen {

    public static final Component NORMAL_MOVES = Component.translatable("jcraft.gui.normal_moves");
    public static final Component SPECIAL_MOVES = Component.translatable("jcraft.gui.special_moves");
    public static final ResourceLocation MENU_SCREEN = JCraft.id("textures/gui/menu_screen.png");
    public static final ResourceLocation MENU_BOXES = JCraft.id("textures/gui/menu_boxes.png");
    public static final ResourceLocation MENU_EXTRAS = JCraft.id("textures/gui/menu_extras.png");

    protected int tick;
    protected StandEntity<?,?> stand;
    protected List<Integer> skins;

    SingleLine standName;
    MovesList normalMoves;
    MovesList specialMoves;
    SingleLine skinName;
    BnbList bnbList;

    public MainMenuScreen() {
        super(Component.literal("JCraft Menu"));
        final LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            skins = List.of();
            return;
        }
        final CommonStandComponent standData = JComponentPlatformUtils.getStandComponent(player);
        final StandType type = standData.getType();
        if (!StandTypeUtil.isNone(type)) {
            stand = type.createEntity(player.level());
            final int skin = standData.getSkin();
            stand.setSkin(skin);
            stand.setVirtual(true);
            stand.tickCount = stand.getStandData().getSummonData().getAnimDuration() + 1;
            stand.setRawState(stand.getIdleState().ordinal());
        }
        skins = standData.getSkinsFor(type);
    }

    // add components in this method
    @Override
    protected void init() {
        final Minecraft instance = Minecraft.getInstance();
        if (stand != null) {
            final int upperLeftX = upperLeftX();
            final int upperLeftY = upperLeftY();
            standName = new SingleLine(instance, 63, 16, upperLeftY - 16, upperLeftY, 10, stand.getStandData().getInfo().getName());
            standName.setLeftPos(upperLeftX + 166);
            addRenderableWidget(standName);
            normalMoves = new MovesList(instance, 58, 88, upperLeftY + 9, upperLeftY + 97, 9, false);
            normalMoves.setLeftPos(upperLeftX + 11);
            addRenderableWidget(normalMoves);
            specialMoves = new MovesList(instance, 58, 88, upperLeftY + 107, upperLeftY + 195, 9, true);
            specialMoves.setLeftPos(upperLeftX + 11);
            addRenderableWidget(specialMoves);
            skinName = new SingleLine(instance, 58, 16, upperLeftY + 128, upperLeftY + 144, 10, getSkinName(), StandDiscItem.SKIN_LEVEL_COLORS[stand.getSkin()].getValue());
            skinName.setLeftPos(upperLeftX + 164);
            addRenderableWidget(skinName);
            bnbList = new BnbList(instance, 58, 186, upperLeftY + 9, upperLeftY + 195, 9*2);
            bnbList.setLeftPos(upperLeftX + 87);
            addRenderableWidget(bnbList);
        }
        /*final int skinBtnY = 6*height/7 + 10;
        final int skinBtnHeight = height - skinBtnY;
        final Button prevSkinBtn = Button.builder(Component.literal("<"), button -> setDisplayedSkin(stand.getSkin()-1))
                .bounds(3*width/4, skinBtnY, Math.max(2, 5*width/6 - 3*width/4), Math.max(2, skinBtnHeight))
                .build();
        addRenderableWidget(prevSkinBtn);
        applySkinBtn = Button.builder(Component.translatable("jcraft.gui.apply_skin"), button -> applySkin())
                .bounds(5*width/6, skinBtnY, Math.max(2, 11*width/12 - 5*width/6), Math.max(2, skinBtnHeight))
                .build();
        addRenderableWidget(applySkinBtn);
        final Button nextSkinBtn = Button.builder(Component.literal(">"), button -> setDisplayedSkin(stand.getSkin()+1))
                .bounds(11*width/12, skinBtnY, Math.max(2, width - 11*width/12), Math.max(2, skinBtnHeight))
                .build();
        addRenderableWidget(nextSkinBtn);*/
    }

    protected int upperLeftX() {
        return width / 2 - 116;
    }

    protected int upperLeftY() {
        return height / 2 - 100;
    }

    protected boolean hasMultipleSkins() {
        if (stand != null) {
            return stand.getStandData().getInfo().getSkinCount() > 1;
        }
        return false;
    }

    protected void setDisplayedSkin(final int skin) {
        final int skinCount = stand.getStandData().getInfo().getSkinCount();
        final int actualSkin = (skin + skinCount) % skinCount;
        stand.setSkin(actualSkin);
        skinName.setText(getSkinName());
        skinName.setColor(StandDiscItem.SKIN_LEVEL_COLORS[actualSkin].getValue());
    }

    protected boolean canApplySkin(final int skin) {
        final int skinCount = stand.getStandData().getInfo().getSkinCount();
        final int actualSkin = (skin + skinCount) % skinCount;
        final LocalPlayer player = Minecraft.getInstance().player;
        boolean lockedSkins = JServerConfig.LOCKED_SKINS.getValue();
        return (player != null && player.isCreative()) || !lockedSkins || skins.contains(actualSkin);
    }

    protected void applySkin() {
        final int skin = stand.getSkin();
        final LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        final CommonStandComponent standData = JComponentPlatformUtils.getStandComponent(player);
        final StandType type = standData.getType();
        if (!StandTypeUtil.isNone(type)) {
            standData.setSkin(skin);
            StandEntity<?,?> standEntity = JUtils.getStand(player);
            if (standEntity != null) {
                standEntity.setSkin(skin);
            }
        }
    }

    protected Component getSkinName() {
        final int skin = stand.getSkin();
        if (skin == 0) {
            return StandDiscItem.DEFAULT_SKIN;
        }
        return stand.getStandData().getInfo().getSkinNames().get(skin - 1);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (stand != null) {
            stand.tick();
        }
        if (standName != null) {
            standName.tick();
        }
        if (normalMoves != null) {
            normalMoves.tick();
        }
        if (specialMoves != null) {
            specialMoves.tick();
        }
        if (skinName != null) {
            skinName.tick();
        }
        if (bnbList != null) {
            bnbList.tick();
        }
        tick++;
    }

    // draw text in this method
    @Override
    public void render(final @NonNull GuiGraphics guiGraphics, final int mouseX, final int mouseY, final float partialTick) {
        renderBackground(guiGraphics);
        final int upperLeftX = upperLeftX();
        final int upperLeftY = upperLeftY();
        guiGraphics.blit(MENU_SCREEN, upperLeftX, upperLeftY, 12, 21, 233, 204);
        guiGraphics.blit(MENU_EXTRAS, upperLeftX - 11, upperLeftY - 18, 1, 3, 38, 35); // star
        guiGraphics.blit(MENU_BOXES, upperLeftX + 5, upperLeftY - 16, 19, 5, 226, 214);
        if (hasMultipleSkins()) {
            guiGraphics.blit(MENU_EXTRAS, upperLeftX + 165, upperLeftY + 109, 3, 56, 15, 15); // skin left arrow
            guiGraphics.blit(MENU_EXTRAS, upperLeftX + 208, upperLeftY + 109, 46, 56, 15, 15); // skin right arrow
        }
        else {
            guiGraphics.blit(MENU_EXTRAS, upperLeftX + 165, upperLeftY + 109, 3, 72, 15, 15); // skin left arrow (not)
            guiGraphics.blit(MENU_EXTRAS, upperLeftX + 208, upperLeftY + 109, 46, 72, 15, 15); // skin right arrow (not)
        }
        if (stand != null && canApplySkin(stand.getSkin())) {
            guiGraphics.blit(MENU_EXTRAS, upperLeftX + 181, upperLeftY + 109, 19, 56, 26, 15); // skin apply
        }
        else {
            guiGraphics.blit(MENU_EXTRAS, upperLeftX + 181, upperLeftY + 109, 19, 72, 26, 15); // skin apply (not)
        }
        super.render(guiGraphics, mouseX, mouseY, partialTick); // takes care of the scroll widgets and such
        if (stand != null) {
            // stand render
            final int standRenderX = upperLeftX + 194, standRenderY = upperLeftY + 103;
            InventoryScreen.renderEntityInInventoryFollowsMouse(guiGraphics, standRenderX, standRenderY, 45, standRenderX - mouseX, standRenderY - mouseY, stand);
        }
        int go1xo = 0, go1yo = 0, go2xo = 0, go2yo = 0;
        switch (tick % 4) {
            case 0 -> {
                go1xo = -1;
                go2xo = 1;
            }
            case 1 -> {
                go1yo = -1;
                go2yo = 1;
            }
            case 2 -> {
                go1xo = 1;
                go2xo = -1;
            }
            case 3 -> {
                go1yo = 1;
                go2yo = -1;
            }
        }
        guiGraphics.blit(MENU_EXTRAS, upperLeftX + 192 + go1xo, upperLeftY + 196 + go1yo, 4, 155, 23, 23); // go
        guiGraphics.blit(MENU_EXTRAS, upperLeftX + 215 + go2xo, upperLeftY + 174 + go2yo, 4, 155, 23, 23); // go
        guiGraphics.blit(MENU_EXTRAS, upperLeftX - 5, upperLeftY + 189, 3, 93, 142, 30); // arrow
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (stand != null) {
            final MoveMap<?,?> moveMap = stand.getMoveMap();
            /*
            if (mouseX >= 3f * width / 4 && mouseY >= height / 7f + 10 && mouseY < 6f * height / 7 + 10) {
                final SoundEvent summonSound = stand.getStandData().getSummonData().getSound();
                final LocalPlayer player = Minecraft.getInstance().player;
                if (player != null && summonSound != null) {
                    player.playSound(summonSound);
                    return true;
                }
            }
            if (!moveMap.getEntries(MoveClass.LIGHT).isEmpty() && mouseX >= 10 && mouseX < width/4 + 10 && mouseY >= 2*height/7 + 10 && mouseY <= 3*height/7 + 10) {
                Minecraft.getInstance().setScreen(new MoveScreen(stand, moveMap.getEntries(MoveClass.LIGHT).iterator().next()));
                return true;
            }
            if (!moveMap.getEntries(MoveClass.HEAVY).isEmpty() && mouseX >= 10 && mouseX < width/4 + 10 && mouseY >= 3*height/7 + 10 && mouseY <= 4*height/7 + 10) {
                Minecraft.getInstance().setScreen(new MoveScreen(stand, moveMap.getEntries(MoveClass.HEAVY).iterator().next()));
                return true;
            }
            if (!moveMap.getEntries(MoveClass.BARRAGE).isEmpty() && mouseX >= 10 && mouseX < width/4 + 10 && mouseY >= 4*height/7 + 10 && mouseY <= 5*height/7 + 10) {
                Minecraft.getInstance().setScreen(new MoveScreen(stand, moveMap.getEntries(MoveClass.BARRAGE).iterator().next()));
                return true;
            }
            if (!moveMap.getEntries(MoveClass.UTILITY).isEmpty() && mouseX >= 10 && mouseX < width/4 + 10 && mouseY >= 5*height/7 + 10 && mouseY <= 6*height/7 + 10) {
                Minecraft.getInstance().setScreen(new MoveScreen(stand, moveMap.getEntries(MoveClass.UTILITY).iterator().next()));
                return true;
            }
            if (!moveMap.getEntries(MoveClass.SPECIAL1).isEmpty() && mouseX >= width/4 + 10 && mouseX < width/2 + 10 && mouseY >= 2*height/7 + 10 && mouseY <= 3*height/7 + 10) {
                Minecraft.getInstance().setScreen(new MoveScreen(stand, moveMap.getEntries(MoveClass.SPECIAL1).iterator().next()));
                return true;
            }
            if (!moveMap.getEntries(MoveClass.SPECIAL2).isEmpty() && mouseX >= width/4 + 10 && mouseX < width/2 + 10 && mouseY >= 3*height/7 + 10 && mouseY <= 4*height/7 + 10) {
                Minecraft.getInstance().setScreen(new MoveScreen(stand, moveMap.getEntries(MoveClass.SPECIAL2).iterator().next()));
                return true;
            }
            if (!moveMap.getEntries(MoveClass.SPECIAL3).isEmpty() && mouseX >= width/4 + 10 && mouseX < width/2 + 10 && mouseY >= 4*height/7 + 10 && mouseY <= 5*height/7 + 10) {
                Minecraft.getInstance().setScreen(new MoveScreen(stand, moveMap.getEntries(MoveClass.SPECIAL3).iterator().next()));
                return true;
            }
            if (!moveMap.getEntries(MoveClass.ULTIMATE).isEmpty() && mouseX >= width/4 + 10 && mouseX < width/2 + 10 && mouseY >= 5*height/7 + 10 && mouseY <= 6*height/7 + 10) {
                Minecraft.getInstance().setScreen(new MoveScreen(stand, moveMap.getEntries(MoveClass.ULTIMATE).iterator().next()));
                return true;
            }
            */
            final int upperLeftX = upperLeftX();
            final int upperLeftY = upperLeftY();
            if (hasMultipleSkins()) {
                if (mouseX >= upperLeftX + 165 && mouseX <= upperLeftX + 180 && mouseY >= upperLeftY + 109 && mouseY <= upperLeftY + 124) {
                    setDisplayedSkin(stand.getSkin() - 1);
                    return true;
                }
                if (mouseX >= upperLeftX + 208 && mouseX <= upperLeftX + 223 && mouseY >= upperLeftY + 109 && mouseY <= upperLeftY + 124) {
                    setDisplayedSkin(stand.getSkin() + 1);
                    return true;
                }
            }
            if (canApplySkin(stand.getSkin()) && mouseX >= upperLeftX + 181 && mouseX <= upperLeftX + 207 && mouseY >= upperLeftY + 109 && mouseY <= upperLeftY + 124) {
                applySkin();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
        return super.mouseReleased(mouseX, mouseY, button);
    }

    //    @Override
//    protected void renderBg(final GuiGraphics guiGraphics, final float partialTick, final int mouseX, final int mouseY) {
//        guiGraphics.blit(JCraft.id("textures/gui/menu_screen.png"), leftPos, topPos, 0, 0, this.imageWidth, this.imageHeight);
//    }
//
//    protected void renderLabels(final GuiGraphics guiGraphics, final int mouseX, final int mouseY) {
//        int row = 0;
//        drawText(guiGraphics, this.title, row++, 0);
//        if (stand == null || StandTypeUtil.isNone(stand.getStandType())) {
//            drawText(guiGraphics, JStandTypeRegistry.NONE.get().getData().getInfo().getName(), row++, 0);
//        }
//        else {
//            StandInfo info = stand.getStandData().getInfo();
//            drawText(guiGraphics, info.getName(), row++, 0);
//            final String desc = String.format("entity.%s.%s%s.info.desc", JCraft.MOD_ID, info.getName(),
//                    stand.getModeOrdinal() == 0 ? "" : Integer.toString(stand.getModeOrdinal()));
//            drawText(guiGraphics, Component.translatable(desc), row++, 0);
//            drawText(guiGraphics, Component.literal("PROS"), row++, 0);
//            final int pros = info.getProCount();
//            final String proFormatted = "entity.%s.%s.info.pro%d";
//            for (int p = 1; p <= pros; p++) {
//                final Component pro = Component.literal("● ").append(Component.translatable(
//                        String.format(proFormatted, JCraft.MOD_ID, info.getNameKey(), p)));
//                drawText(guiGraphics, pro, row++, 0);
//            }
//            drawText(guiGraphics, Component.literal("CONS"), row++, 0);
//            final int cons = info.getConCount();
//            final String conFormatted = "entity.%s.%s.info.con%d";
//            for (int c = 1; c <= cons; c++) {
//                final Component pro = Component.literal("● ").append(Component.translatable(
//                        String.format(conFormatted, JCraft.MOD_ID, info.getNameKey(), c)));
//                drawText(guiGraphics, pro, row++, 0);
//            }
//        }
//    }
//
//    protected void drawText(final GuiGraphics guiGraphics, final Component text, final int row, final int col) {
//        drawText(guiGraphics, text, row, col, 4210752);
//    }
//
//    protected void drawText(final GuiGraphics guiGraphics, final Component text, final int row, final int col, final int color) {
//        guiGraphics.drawString(this.font, text, this.titleLabelX+10*col, this.titleLabelY+10*row, color, false);
//    }

    @Environment(EnvType.CLIENT)
    class SingleLine extends ObjectSelectionList<TruncatedText> {

        final @NonNull TruncatedText truncatedText;

        public SingleLine(final Minecraft minecraft, final int width, final int height, final int y0, final int y1, final int itemHeight, final @NonNull Component text, final int color) {
            super(minecraft, width, height, y0, y1, itemHeight);
            truncatedText = new TruncatedText(text, font, color, width);
            addEntry(truncatedText);
            setRenderBackground(false);
            setRenderTopAndBottom(false);
        }

        public SingleLine(final Minecraft minecraft, final int width, final int height, final int y0, final int y1, final int itemHeight, final @NonNull Component text) {
            this(minecraft, width, height, y0, y1, itemHeight, text, 16777215);
        }

        public void tick() {
            truncatedText.tick();
        }

        public void setText(final @NonNull Component text) {
            truncatedText.setText(text);
            tick = 0;
        }

        public void setColor(final int color) {
            truncatedText.setColor(color);
        }

        @Override
        public int getRowWidth() {
            return width;
        }

        @Override
        protected int getScrollbarPosition() {
            return getRowRight();
        }

    }

    @Environment(EnvType.CLIENT)
    class MovesList extends ObjectSelectionList<TruncatedText> {

        public MovesList(final Minecraft minecraft, final int width, final int height, final int y0, final int y1, final int itemHeight, final boolean special) {
            super(minecraft, width, height, y0, y1, itemHeight);
            setRenderBackground(false);
            setRenderTopAndBottom(false);
            if (stand != null) {
                final MoveMap<?,?> moveMap = stand.getMoveMap();
                if (!special && !moveMap.getEntries(MoveClass.LIGHT).isEmpty()) {
                    addMove(moveMap.getEntries(MoveClass.LIGHT).iterator().next());
                }
                if (!special && !moveMap.getEntries(MoveClass.HEAVY).isEmpty()) {
                    addMove(moveMap.getEntries(MoveClass.HEAVY).iterator().next());
                }
                if (!special && !moveMap.getEntries(MoveClass.BARRAGE).isEmpty()) {
                    addMove(moveMap.getEntries(MoveClass.BARRAGE).iterator().next());
                }
                if (!special && !moveMap.getEntries(MoveClass.UTILITY).isEmpty()) {
                    addMove(moveMap.getEntries(MoveClass.UTILITY).iterator().next());
                }
                if (special && !moveMap.getEntries(MoveClass.SPECIAL1).isEmpty()) {
                    addMove(moveMap.getEntries(MoveClass.SPECIAL1).iterator().next());
                }
                if (special && !moveMap.getEntries(MoveClass.SPECIAL2).isEmpty()) {
                    addMove(moveMap.getEntries(MoveClass.SPECIAL2).iterator().next());
                }
                if (special && !moveMap.getEntries(MoveClass.SPECIAL3).isEmpty()) {
                    addMove(moveMap.getEntries(MoveClass.SPECIAL3).iterator().next());
                }
                if (special && !moveMap.getEntries(MoveClass.ULTIMATE).isEmpty()) {
                    addMove(moveMap.getEntries(MoveClass.ULTIMATE).iterator().next());
                }
            }
        }

        private void addMove(final MoveMap.Entry<?, ?> move) {
            addEntry(new TruncatedText(move.getMove().getName().copy().withStyle(ChatFormatting.LIGHT_PURPLE), font, 58));
            final Component text = Component.empty()
                    .append(move.getMoveClass().getFriendlyName())
                    .append(Component.empty()
                            .append(Component.literal(" ("))
                            .append(move.getMoveClass().getKey().copy().withStyle(ChatFormatting.AQUA))
                            .append(Component.literal(")")));
            addEntry(new TruncatedText(text, font, 58));
        }

        public void tick() {
            for (int i = 0; i < getItemCount(); i++) {
                getEntry(i).tick();
            }
        }

        @Override
        public int getRowWidth() {
            return 58;
        }

        @Override
        protected int getScrollbarPosition() {
            return upperLeftX() + 67;
        }

    }

    @Environment(EnvType.CLIENT)
    class BnbList extends ObjectSelectionList<TruncatedText> {

        public BnbList(final Minecraft minecraft, final int width, final int height, final int y0, final int y1, final int itemHeight) {
            super(minecraft, width, height, y0, y1, itemHeight);
            setRenderBackground(false);
            setRenderTopAndBottom(false);
            addEntry(new TruncatedText(Component.literal("1"), font, 58));
            addEntry(new TruncatedText(Component.literal("this is a test, baka"), font, 58));
            addEntry(new TruncatedText(Component.literal("this is a test 10, baka"), font, 58));
            addEntry(new TruncatedText(Component.literal("this is a test 100, baka"), font, 58));
        }

        public void tick() {
            for (int i = 0; i < getItemCount(); i++) {
                getEntry(i).tick();
            }
        }

        @Override
        public int getRowWidth() {
            return 58;
        }

        @Override
        protected int getScrollbarPosition() {
            return upperLeftX() + 145;
        }

    }

}
