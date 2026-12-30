package aimod.common.util;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.GdxRuntimeException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * 贴图缓存加载器，避免重复读取纹理造成显存泄漏。
 */
public final class TextureLoader {

    private static final Logger logger = LogManager.getLogger(TextureLoader.class.getName());
    private static final Map<String, Texture> textures = new HashMap<>();

    private TextureLoader() {
    }

    public static Texture getTexture(String texturePath) {
        if (textures.containsKey(texturePath)) {
            return textures.get(texturePath);
        }
        try {
            Texture texture = new Texture(texturePath);
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            textures.put(texturePath, texture);
            return texture;
        } catch (GdxRuntimeException e) {
            logger.error("无法加载贴图资源: {}", texturePath, e);
            return null;
        }
    }
}
