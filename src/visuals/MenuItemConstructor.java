package visuals;

import algorithms.Algorithm;
import algorithms.AlgorithmHolder;
import algorithms.ECB;
import algorithms.MAC;
import analysis.Analysis;
import ciphers.CipherHolder;
import hashfunctions.HashFunction;
import hashfunctions.HashFunctionHolder;
import mac.HMAC;
import java.util.AbstractMap;
import widgets.FileFrame;
import workers.*;
import hashfunctions.Streebog;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;


public class MenuItemConstructor {
    private static MenuItemConstructor instance;
    private final JDesktopPane target;

    private MenuItemConstructor(JDesktopPane target) {
        this.target = target;
    }

    public static MenuItemConstructor get(JDesktopPane target) {
        if (instance == null) {
            instance = new MenuItemConstructor(target);
        }
        return instance;
    }


    public enum Mode {
        ENCRYPT, DECRYPT
    }


    public JMenuItem fileCreateItem(String name, Callable<FileFrame> act) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                SwingUtilities.invokeLater(() -> {
                    try {
                        FileFrame frame = act.call();
                        if (frame != null) {
                            frame.display(target);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        });
    }

    private FileFrame selectedFile() {
        return currentFile(target);
    }

    /**
     * The file the commands work on: the active window if it is a file, otherwise the frontmost open file
     * (so an open visualization window does not hide the file behind it). JDesktopPane keeps returning a
     * frame as "selected" after it has been closed, so closed frames are ignored.
     */
    public static FileFrame currentFile(JDesktopPane desktop) {
        JInternalFrame active = desktop.getSelectedFrame();
        if (active instanceof FileFrame file && isOpen(active)) return file;
        for (JInternalFrame frame : desktop.getAllFrames()) {   // front to back
            if (frame instanceof FileFrame file && isOpen(frame)) return file;
        }
        return null;
    }

    private static boolean isOpen(JInternalFrame frame) {
        return !frame.isClosed() && frame.getParent() != null;
    }

    private JMenuItem encodeItem(String name, AlgorithmHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                FileFrame selected = selectedFile();
                if (selected == null) {
                    GeneralExecutor.showNoFileSelected(target, "Encryption");
                    return;
                }
                Algorithm algorithm = InputDialogConstructor.get(target).algorithmDialog(holder);
                if (algorithm == null) return;
                GeneralExecutor executor = new GeneralExecutor(target, "Encryption",
                        () -> algorithm.encrypt(selected.getByteContent()),
                        (byte[] value) -> selected.process(value, "encrypted"));
                executor.execute();
            }
        });
    }

    private JMenuItem decodeItem(String name, AlgorithmHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                FileFrame selected = selectedFile();
                if (selected == null) {
                    GeneralExecutor.showNoFileSelected(target, "Decryption");
                    return;
                }
                Algorithm algorithm = InputDialogConstructor.get(target).algorithmDialog(holder);
                if (algorithm == null) return;
                GeneralExecutor executor = new GeneralExecutor(target, "Decryption",
                        () -> algorithm.decrypt(selected.getByteContent()),
                        (byte[] value) -> selected.process(value, "decrypted"));
                executor.execute();
            }
        });
    }

    public JMenuItem encodeDecodeItem(String name, AlgorithmHolder holder, Mode mode) {
        return mode == Mode.ENCRYPT ? encodeItem(name, holder) : decodeItem(name, holder);
    }

    public JMenuItem subscribeItem(String name, CipherHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                FileFrame selected = selectedFile();
                if (selected == null) {
                    GeneralExecutor.showNoFileSelected(target, "MAC Generation");
                    return;
                }
                MAC mac = InputDialogConstructor.get(target).macDialog(holder);
                if (mac == null) return;
                GeneralExecutor executor = new GeneralExecutor(target, "MAC Generation",
                        () -> mac.subscribe(selected.getByteContent()),
                        (byte[] value) -> selected.process(value, "subscribed"));
                executor.execute();
            }
        });
    }

    public JMenuItem analyzeItem(String name, AlgorithmHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                FileFrame selected = selectedFile();
                if (selected == null) {
                    GeneralExecutor.showNoFileSelected(target, "Analysis");
                    return;
                }
                Analysis analysis = InputDialogConstructor.get(target).analysisDialog(holder);
                if (analysis == null) return;
                AnalysisExecutor executor = new AnalysisExecutor(analysis, selected.getByteContent(), target, (byte[] key) -> {
                    Algorithm algo = holder.instantiate(key, analysis.initialVector, analysis.padding);
                    return selected.process(algo.decrypt(selected.getByteContent()), "analyzed");
                });
                executor.start();
            }
        });
    }


    public JMenuItem visualizeKuznyechikRoundItem(String name, CipherHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                AbstractMap.SimpleEntry<ECB, byte[]> result = InputDialogConstructorKuznyechikRound.get(target).visualizationDialog(holder);
                if (result == null) return;
                VisualizationKuznyechikRoundExecutor executor = new VisualizationKuznyechikRoundExecutor(target, result.getKey(), result.getValue());
                executor.execute();
            }
        });
    }

    public JMenuItem visualizeMagmaRoundItem(String name, CipherHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                AbstractMap.SimpleEntry<ECB, byte[]> result = InputDialogConstructorMagmaRound.get(target).visualizationDialog(holder);
                if (result == null) return;
                VisualizationExecutorMagmaRound executor = new VisualizationExecutorMagmaRound(target, result.getKey(), result.getValue());
                executor.execute();
            }
        });
    }

    public JMenuItem visualizeMagmaKeyItem(String name, CipherHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                AbstractMap.SimpleEntry<ECB, byte[]> result = InputDialogConstructorExpandMagmaKey.get(target).visualizationDialog(holder);
                if (result == null) return;
                VisualizationExecutorMagmaKey executor = new VisualizationExecutorMagmaKey(target, result.getKey(), result.getValue());
                executor.execute();
            }
        });
    }

    public JMenuItem visualizeExpandKeyItem(String name, CipherHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                AbstractMap.SimpleEntry<ECB, byte[]> result = InputDialogConstructorExpandKuznyechikKey.get(target).visualizationDialog(holder);
                if (result == null) return;
                VisualizationExpandKeyExecutor executor = new VisualizationExpandKeyExecutor(target, result.getKey(), result.getValue());
                executor.execute();
            }
        });
    }

    public JMenuItem visualizeRegister(String name, CipherHolder holder) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                AbstractMap.SimpleEntry<ECB, byte[]> result = InputDialogConstructor.get(target).visualizationDialog(holder);
                if (result == null) return;
                VisualizationRegisterExecutor executor = new VisualizationRegisterExecutor(target, result.getKey(), result.getValue());
                executor.execute();
            }
        });
    }

    public JMenuItem streebogItem(String name, int length, HashFunctionHolder hashfunction) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                FileFrame selected = selectedFile();
                if (selected == null) {
                    GeneralExecutor.showNoFileSelected(target, "Hashing");
                    return;
                }

                HashFunction streebog = hashfunction.instantiate(length);//= new Streebog(length);
                GeneralExecutor executor;
                if(length == 256) {
                    executor = new GeneralExecutor(target, "Hashing Streebog-256",
                            ()-> streebog.get_hash(selected.getByteContent()),
                            (byte[] value) -> selected.process(value, "streebog-256"));
                }
                else {
                    executor = new GeneralExecutor(target, "Hashing Streebog-512",
                            ()-> streebog.get_hash(selected.getByteContent()),
                            (byte[] value) -> selected.process(value, "streebog-512"));
                }
                executor.execute();
            }
        });
    }

    public JMenuItem visualizeStreebogItem(String name, int length, HashFunctionHolder hashfunction) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                FileFrame selected = selectedFile();
                if (selected == null) {
                    GeneralExecutor.showNoFileSelected(target, "Hashing");
                    return;
                }
                HashFunction streebog = hashfunction.instantiateWithState(length);
                VisualizationStreebogExecutor executor;
                if(length == 256) {
                    executor = new VisualizationStreebogExecutor(target, selected.getByteContent(), streebog);
                }
                else {
                    executor = new VisualizationStreebogExecutor(target, selected.getByteContent(), streebog);
                }
                executor.execute();
            }
        });
    }

    public JMenuItem HMACItem(String name, int length) {
        return new JMenuItem(new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent ae) {
                FileFrame selected = selectedFile();
                if (selected == null) {
                    GeneralExecutor.showNoFileSelected(target, "HMAC-256");
                    return;
                }

                Streebog streebog = new Streebog(length);
                HMAC hmac = InputDialogConstructor.get(target).hmacDialog(streebog, selected.getByteContent());
                if (hmac == null) return;
                GeneralExecutor executor = new GeneralExecutor(target, "HMAC-256",
                        hmac::computeHMAC, (byte[] value) -> selected.process(value, "HMAC-256"));
                executor.execute();
            }
        });
    }
}
