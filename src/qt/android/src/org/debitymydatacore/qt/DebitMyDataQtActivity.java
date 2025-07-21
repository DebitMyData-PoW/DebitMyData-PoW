package org.debitmydatacore.qt;

import android.os.Bundle;
import android.system.ErrnoException;
import android.system.Os;

import org.qtproject.qt5.android.bindings.QtActivity;

import java.io.File;

public class DebitMyDataQtActivity extends QtActivity
{
    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        final File debitmydataDir = new File(getFilesDir().getAbsolutePath() + "/.debitmydata");
        if (!debitmydataDir.exists()) {
            debitmydataDir.mkdir();
        }

        super.onCreate(savedInstanceState);
    }
}
