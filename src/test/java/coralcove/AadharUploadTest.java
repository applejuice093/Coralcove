package coralcove;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import coralcove.ui.AadharUtils;
import coralcove.util.AppException;
import java.io.File;
import org.junit.jupiter.api.Test;

public class AadharUploadTest {

    @Test
    public void acceptsCommonImageExtensionsCaseInsensitively() {
        assertEquals("png", AadharUtils.imageExtension("card.PNG"));
        assertEquals("jpeg", AadharUtils.imageExtension("scan.front.jpeg"));
        assertEquals("jpg", AadharUtils.imageExtension(" aadhar.jpg "));
    }

    @Test
    public void rejectsNonImagesAndMissingExtensions() {
        assertThrows(AppException.class, () -> AadharUtils.imageExtension("card.pdf"));
        assertThrows(AppException.class, () -> AadharUtils.imageExtension("setup.exe"));
        assertThrows(AppException.class, () -> AadharUtils.imageExtension("card"));
        assertThrows(AppException.class, () -> AadharUtils.imageExtension(".png"));
        assertThrows(AppException.class, () -> AadharUtils.imageExtension("card."));
        assertThrows(AppException.class, () -> AadharUtils.imageExtension(null));
    }

    @Test
    public void refusesToSaveAMissingFile() {
        assertThrows(AppException.class, () -> AadharUtils.saveUploadedAadhar(1, null));
        assertThrows(AppException.class,
                () -> AadharUtils.saveUploadedAadhar(1, new File("does-not-exist-" + System.nanoTime() + ".png")));
    }
}
