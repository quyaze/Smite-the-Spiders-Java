package quyaze.stsj.lwjgl3;

import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.tools.texturepacker.TexturePacker;

import quyaze.stsj.SmiteTheSpiders;

/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
    private static boolean fullscreen = false;
    
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired(args)) return; // This handles macOS support and helps on Windows.
        
        for (String arg : args) switch(arg)
        {
            //  Pack textures into an atlas during development
            case "--texture-packer": {
                TexturePacker.process("images", "packed", "packed");
                break;
            }
            
            case "--f": {
                fullscreen = true;
                break;
            }
        }
        
        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new SmiteTheSpiders(), getDefaultConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        DisplayMode displayMode = Lwjgl3ApplicationConfiguration.getDisplayMode();
        
        configuration.setTitle("Smite the Spiders");
        configuration.useVsync(true);
        configuration.setForegroundFPS(displayMode.refreshRate + 1);
        if (fullscreen) configuration.setFullscreenMode(displayMode);
        else configuration.setWindowedMode(640, 480);
        configuration.setWindowIcon(
            "icon_16.png",
            "icon_24.png",
            "icon_32.png",
            "icon_48.png",
            "icon_64.png"
        );
        
        // implementation "com.badlogicgames.gdx:gdx-lwjgl3-angle:$gdxVersion"
        // configuration.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.ANGLE_GLES20, 0, 0);
        
        return configuration;
    }
}