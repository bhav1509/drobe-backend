package com.drobe.backend.media;

import java.io.IOException;
import java.nio.file.Path;

public interface BackgroundRemovalService {
    BackgroundRemovalResult removeBackground(Path originalPath) throws IOException, InterruptedException;
}
