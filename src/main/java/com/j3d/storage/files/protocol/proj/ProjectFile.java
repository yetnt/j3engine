package com.j3d.storage.files.protocol.proj;

import com.j3d.StaticRefs;
import com.j3d.storage.errs.J3DFileException;
import com.j3d.storage.errs.ProjectFileException;
import com.j3d.storage.files.protocol.FileProtocol;
import com.j3d.storage.files.protocol.GenericFileProtocol;
import com.j3d.storage.files.protocol.UnsupportedVersionException;
import com.j3d.threads.LongTask;
import com.j3d.ui.dialog.Spinner;
import com.j3d.ui.engine.EngineFrame;

import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 *  ProjectFile is an abstract base class for J3D project file protocols.
 * It defines the common interface and properties for reading and writing
 * project files (typically .j3p files) of different versions.
 * <p>
 * Concrete implementations, such as {@link PF1}, {@link PF2} or {@link PF3},
 * handle the specific serialization and deserialization logic for their respective
 * file formats.
 * </p>
 * <p>
 * This class also provides utility methods for retrieving specific protocol
 * versions based on an integer identifier.
 * </p>
 * @see PF1
 * @see PF2
 * @see PF3
 * @author Lehlogonolo Poole
 */
public abstract sealed class ProjectFile extends GenericFileProtocol implements FileProtocol
permits PF1, PF2, PF3, PF4 {

    private final int VERSION;
    private final String HEADER = "PROJECT";
    private final String EXTENSION = "j3p";
    private final Set<PF> convertibleTo;
    private final Set<PF> convertibleFrom;

    /**
     * Da default constructor
     * @param version The version of this project file protocol
     * @param convertibleTo The set of FileProtocol that this can be upgraded to.
     * @param convertibleFrom The set of FileProtocol that can upgrade to this.
     */
    public ProjectFile(int version, Set<PF> convertibleTo, Set<PF> convertibleFrom) {
        this.VERSION = version;
        this.convertibleTo = convertibleTo;
        this.convertibleFrom = convertibleFrom;
    }

    /**
     * Converts a {@link Color} object to its integer ARGB representation.
     * The integer includes the alpha component.
     * @param col The {@link Color} object to convert.
     * @return The integer representation of the color, including alpha.
     */
    public static int colToInt(Color col) {
        return col.getRGB();
    }

    /**
     * Converts an integer RGB representation back to a {@link Color} object.
     * The integer is expected to include the alpha component (ARGB format).
     * @param col The integer representation of the colour.
     * @return A new {@link Color} object.
     */
    public static Color intToCol(int col) {
        return new Color(col, true);
    }

    @Override
    public String getProtocolHeader() {
        return HEADER;
    }

    @Override
    public int getProtocolVersion() {
        return VERSION;
    }

    @Override
    public String getExtension() {
        return EXTENSION;
    }

    @Override
    public Set<PF> convertibleToHigher() {
        return convertibleTo;
    }

    @Override
    public Set<PF> convertibleFromLower() {
        return convertibleFrom;
    }

    @Override
    public abstract <T extends ArrayList> T readFile(String path, String name, Spinner throbber) throws Exception;

    @Override
    public abstract <T extends ArrayList> void writeFile(String path, String name, T data);

    @Override
    public Consumer<DataOutputStream> getHeaderWriter() {
        return dataOutputStream -> {
            try {
                dataOutputStream.writeUTF(getProtocolHeader());
                dataOutputStream.writeInt(getProtocolVersion());
            } catch (IOException e) {
                StaticRefs.getErrs().handle(
                        new ProjectFileException("Error writing project file header", e)
                                .code(10)
                );
            }
        };
    }

    @Override
    public BiConsumer<DataInputStream, Integer> getHeaderReader() throws IOException {
        return (dataInputStream, i)-> {
            try {
                String head = dataInputStream.readUTF();
                int version = dataInputStream.readInt();

                if (!head.equals(getProtocolHeader())) {
                    StaticRefs.getErrs().handle(
                            new ProjectFileException("Invalid Project file protocol header: " + head)
                                    .code(21)
                    );
                }
                if (version > getProtocolVersion()) {
                    // No version can read or possibly convert to a higher version.
                    StaticRefs.getErrs().handle(
                            new ProjectFileException("(Higher version) Unsupported Project file version: " + version)
                                    .code(22)
                    );
                } else if (version < getProtocolVersion()) {
                    // old version.
                    throw new UnsupportedVersionException("An unsupported version ("+version+") was used to load a project file of version (2)", version);
                }
            } catch (IOException e) {
                StaticRefs.getErrs().handle(
                        new ProjectFileException("Error reading project file header", e)
                                .code(20)
                );
            }
        };
    }

    public static ProjectFile getFromVersion(int version) {
        return switch (version) {
            case 1 -> StaticRefs.getProjectFileV1();
            case 2 -> StaticRefs.getProjectFileV2();
            case 3 -> StaticRefs.getProjectFileV3();
            case 4 -> StaticRefs.getProjectFileV4();
            default -> {
                StaticRefs.getErrs().handle(
                        new J3DFileException("Attempt to finder a J3D project version which does not exist")
                );
                yield null;
            }
        };
    }

    /**
     * Handles errors that occur during file loading, particularly {@link UnsupportedVersionException}
     * which indicates an attempt to load an older version of a project file.
     * @param vers The current {@link ProjectFile} instance being used for loading.
     * @param err The exception that occurred during loading.
     * @param loadable A {@link BiConsumer} that accepts the current protocol version and the convertible protocol
     *                 if an {@link UnsupportedVersionException} is caught and a conversion is possible.
     * @implSpec This is intended to catch errors within a {@link LongTask}, an example can be finder
     * within {@link EngineFrame#readFileUsingVers(File, int)}. Where a {@link UnsupportedVersionException}
     * is wrapped within {@link RuntimeException#getCause()}.
     * This is because, the specific {@link ProjectFile} itself will throw {@link UnsupportedVersionException}
     * and due to the operation being within a lambda, it needs a try-catch block, which wraps that error
     * within a {@link RuntimeException}.
     */
    public static void handleErr(ProjectFile vers, Exception err, BiConsumer<Integer, ProjectFile> loadable) {

        if (!(err instanceof RuntimeException rt)) {
            StaticRefs.getErrs().handle(
                    new ProjectFileException(err.getMessage(), err)
            );
            return;
        }

        if (err.getCause() instanceof UnsupportedVersionException uve) {
            int vOld = uve.version;
            FileProtocol convTo = (
                    uve.version < vers.getProtocolVersion()
                            ? vers.convertibleFromLower()
                            : vers.convertibleToHigher()
                    )
                    .stream()
                    .map(
                            ProjectFile.PF::getProjectFile
                    )
                    .filter(
                            v -> v.getProtocolVersion() == vOld
                    ).findFirst().orElse(null);
            if (!(convTo instanceof ProjectFile pj)) {
                StaticRefs.getErrs().handle(
                        new ProjectFileException(
                                "Attempt to load a project file version which cannot be loaded" +
                                        " on this version of J3Engine."
                        ).code(1)
                );
                return;
            }
            loadable.accept(vers.getProtocolVersion(), pj);
        }
    }

    public enum PF {
        V1(StaticRefs::getProjectFileV1),
        V2(StaticRefs::getProjectFileV2),
        V3(StaticRefs::getProjectFileV3),
        V4(StaticRefs::getProjectFileV4);

        PF(Supplier<ProjectFile> pf) {
            projectFile = pf;
        }

        private final Supplier<ProjectFile> projectFile;

        public ProjectFile getProjectFile() {
            return  projectFile.get();
        }

        public static PF fromInt(int n) {
            return switch (n) {
                case 1 -> V1;
                case 2 -> V2;
                case 3 -> V3;
                case 4 -> V4;
                default -> throw new
                        UnsupportedOperationException("No verison of " + n);
            };
        }
    }
}
