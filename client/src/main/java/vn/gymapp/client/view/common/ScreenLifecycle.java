package vn.gymapp.client.view.common;

import java.awt.*;
import java.util.*;
import javax.swing.*;

public interface ScreenLifecycle {
    void onOpen();

    default void invalidateData() {}
}
