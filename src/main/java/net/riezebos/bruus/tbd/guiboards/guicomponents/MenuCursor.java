package net.riezebos.bruus.tbd.guiboards.guicomponents;

import net.riezebos.bruus.tbd.game.gameobjects.player.spaceship.SpaceShip;
import net.riezebos.bruus.tbd.game.gamestate.GameState;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageDatabase;
import net.riezebos.bruus.tbd.visualsandaudio.data.image.ImageEnums;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteAnimation;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteAnimationConfiguration;
import net.riezebos.bruus.tbd.visualsandaudio.objects.SpriteConfigurations.SpriteConfiguration;

import java.awt.image.BufferedImage;
import java.util.List;

public class MenuCursor extends GUIComponent {

    private static final int cursorAnimationFrameDelay = SpaceShip.MutaliskFrameDelay;

    private GUIComponent selectedMenuTile;
    private SpriteAnimation cursorAnimation;

    public MenuCursor(SpriteConfiguration spriteConfiguration) {
        super(spriteConfiguration);
        if (this.spriteConfiguration.getImageType().equals(ImageEnums.ProtossCarrier)) {
            super.setImage(ImageEnums.ProtossCarrierWithoutEngine); //todo ook voor de captain en firefighter de sprites maken en geanimeerd tonen, dan deze regel verwijderen
        }
        initCursorAnimation();
    }

    //Some cursors share their image with an animated player ship (like the Mutalisk), those should keep moving in the menus too
    private void initCursorAnimation() {
        List<BufferedImage> frames = ImageDatabase.getInstance().getAnimation(this.imageEnum);
        if (frames == null || frames.size() <= 1) {
            return;
        }

        SpriteAnimationConfiguration spriteAnimationConfiguration = new SpriteAnimationConfiguration(this.spriteConfiguration, cursorAnimationFrameDelay, true);
        this.cursorAnimation = new SpriteAnimation(spriteAnimationConfiguration);
    }

    private long lastAnimationUpdateMillis; //todo sloppy solution this millis and the way it is used, the problem is that getImage advances the animation, this should not be done by a getter
    @Override
    public BufferedImage getImage() {
        if (cursorAnimation != null) {
            long now = System.currentTimeMillis();
            boolean advance = now - lastAnimationUpdateMillis >= GameState.getInstance().getDELAY();
            if (advance) {
                lastAnimationUpdateMillis = now;
            }
            BufferedImage currentFrame = cursorAnimation.getCurrentFrameImage(advance);
            if (currentFrame != null) {
                return currentFrame;
            }
        }
        return super.getImage();
    }

    public GUIComponent getSelectedMenuTile() {
        return selectedMenuTile;
    }

    public void setSelectedMenuTile(GUIComponent selectedMenuTile) {
        this.selectedMenuTile = selectedMenuTile;
    }

    public int getxDistanceToKeep() {
        return Math.round(this.getWidth());
    }

    public int getYDistanceModification() {
        if (this.imageEnum.equals(ImageEnums.ProtossCarrierWithoutEngine)) {
            return Math.round(this.scale * 15);
        } else return 0;
    }

}
