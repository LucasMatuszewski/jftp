package com.myjavaworld.jftp;

import com.myjavaworld.ftp.RemoteFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferObjectTest {

    @Mock
    RemoteFile remoteFile;

    // ---- Constructor / getters ----

    @Test
    void getDirection_returnsConstructorArg() {
        LocalFile localFile = new LocalFile(new File("/tmp/test.txt"));
        TransferObject to = new TransferObject(TransferObject.DOWNLOAD, localFile, remoteFile);
        assertThat(to.getDirection()).isEqualTo(TransferObject.DOWNLOAD);
    }

    @Test
    void getLocalFile_returnsConstructorArg() {
        LocalFile localFile = new LocalFile(new File("/tmp/test.txt"));
        TransferObject to = new TransferObject(TransferObject.UPLOAD, localFile, remoteFile);
        assertThat(to.getLocalFile()).isSameAs(localFile);
    }

    @Test
    void getRemoteFile_returnsConstructorArg() {
        LocalFile localFile = new LocalFile(new File("/tmp/test.txt"));
        TransferObject to = new TransferObject(TransferObject.DOWNLOAD, localFile, remoteFile);
        assertThat(to.getRemoteFile()).isSameAs(remoteFile);
    }

    // ---- toString() ----

    @Test
    void toString_download_containsLeftArrow() {
        LocalFile localFile = new LocalFile(new File("/tmp/test.txt"));
        when(remoteFile.toString()).thenReturn("/remote/file.txt");
        TransferObject to = new TransferObject(TransferObject.DOWNLOAD, localFile, remoteFile);
        assertThat(to.toString()).contains("-<");
    }

    @Test
    void toString_upload_containsRightArrow() {
        LocalFile localFile = new LocalFile(new File("/tmp/test.txt"));
        when(remoteFile.toString()).thenReturn("/remote/file.txt");
        TransferObject to = new TransferObject(TransferObject.UPLOAD, localFile, remoteFile);
        assertThat(to.toString()).contains("->");
    }
}
