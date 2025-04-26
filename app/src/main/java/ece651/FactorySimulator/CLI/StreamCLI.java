package ece651.FactorySimulator.CLI;

import ece651.FactorySimulator.CLI.Commands.*;
import ece651.FactorySimulator.CLI.Commands.ProgressManagement.*;
import ece651.FactorySimulator.CLI.Commands.UserManagement.IUserManagementCLICommand;
import ece651.FactorySimulator.CLI.Commands.UserManagement.LoginCommand;
import ece651.FactorySimulator.CLI.Commands.UserManagement.RegisterCommand;
import ece651.FactorySimulator.Networking.DTOs.GameProgressSummaryDTO;
import ece651.FactorySimulator.Networking.DTOs.SimulationResponseDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.ResponseCallback;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;
import javafx.util.Pair;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.CountDownLatch;

public class StreamCLI {
    private enum CLICommandPage {USER_MANAGEMENT, PROGRESS_MANAGEMENT, SIMULATION}

    private final InputStream in;
    private final PrintStream out;

    private final NetworkClient client;

    private Map<String, IUserManagementCLICommand> userManagementCommands;
    private Map<String, IProgressManagementCLICommand> progressManagementCommands;
    private Map<String, ISimulationCLICommand> simulationCommands;
    private CLICommandPage currentPage = CLICommandPage.USER_MANAGEMENT;
    private Long currentProgressID = null;
    private SimulationResponseDTO data = null;
    private CountDownLatch responseLatch;

    // Wrappers for the response callback that also releases the lock
    private <T> ResponseCallback<T> wrapCallback(ResponseCallback<T> originalCallback) {
        return new ResponseCallback<T>() {
            @Override
            public void onSuccess(T data) {
                originalCallback.onSuccess(data);
                responseLatch.countDown();
            }

            @Override
            public void onError(String errorMessage) {
                originalCallback.onError(errorMessage);
                responseLatch.countDown();
            }
        };
    }

    private <T> SessionedResponseCallback<T> wrapSessionedCallback(SessionedResponseCallback<T> originalCallback) {
        return new SessionedResponseCallback<T>() {
            @Override
            public void onSuccess(T data) {
                originalCallback.onSuccess(data);
                responseLatch.countDown();
            }

            @Override
            public void onError(String errorMessage) {
                originalCallback.onError(errorMessage);
                responseLatch.countDown();
            }

            @Override
            public void onInvalidSession() {
                originalCallback.onInvalidSession();
                responseLatch.countDown();
            }
        };
    }

    private SimulationResponseCallback wrapSimulationCallback(SimulationResponseCallback originalCallback) {
        return new SimulationResponseCallback() {
            @Override
            public void onSuccess(SimulationResponseDTO data) {
                originalCallback.onSuccess(data);
                responseLatch.countDown();
            }

            @Override
            public void onError(String errorMessage) {
                originalCallback.onError(errorMessage);
                responseLatch.countDown();
            }

            @Override
            public void onInvalidSession() {
                originalCallback.onInvalidSession();
                responseLatch.countDown();
            }
        };
    }

    private SimulationResponseCallback baseSimulationCallback = new SimulationResponseCallback() {
        @Override
        public void onSuccess(SimulationResponseDTO data) {
            refreshStatePrintEvents(data);
        }

        @Override
        public void onError(String errorMessage) {
            printFailed(errorMessage);
        }

        @Override
        public void onInvalidSession() {
            printInvalidSession();
        }
    };

    private void showPageCommands(CLICommandPage page) {
        out.println("Current command page: " + page);
        Set<String> keywords = new HashSet<>();
        switch (page) {
            case USER_MANAGEMENT:
                keywords = userManagementCommands.keySet();
                break;
            case PROGRESS_MANAGEMENT:
                keywords = progressManagementCommands.keySet();
                break;
            case SIMULATION:
                keywords = simulationCommands.keySet();
                break;
        }
        out.println("Available commands: " + String.join(", ", keywords));
    }

    private void loadCommands() {
        userManagementCommands = new HashMap<>();
        RegisterCommand register = new RegisterCommand();
        userManagementCommands.put(register.getKeyword(), register);
        LoginCommand login = new LoginCommand();
        userManagementCommands.put(login.getKeyword(), login);

        progressManagementCommands = new HashMap<>();
        CreateCommand create = new CreateCommand();
        progressManagementCommands.put(create.getKeyword(), create);
        DeleteCommand delete = new DeleteCommand();
        progressManagementCommands.put(delete.getKeyword(), delete);
        InitJsonNamesCommand initJsonNames = new InitJsonNamesCommand();
        progressManagementCommands.put(initJsonNames.getKeyword(), initJsonNames);
        ListCommand list = new ListCommand();
        progressManagementCommands.put(list.getKeyword(), list);
        SelectCommand select = new SelectCommand();
        progressManagementCommands.put(select.getKeyword(), select);

        simulationCommands = new HashMap<>();
        BuildCommand build = new BuildCommand();
        simulationCommands.put(build.getKeyword(), build);
        FinishCommand finish = new FinishCommand();
        simulationCommands.put(finish.getKeyword(), finish);
        RenameCommand rename = new RenameCommand();
        RequestCommand request = new RequestCommand();
        simulationCommands.put(request.getKeyword(), request);
        RouteCommand route = new RouteCommand();
        simulationCommands.put(route.getKeyword(), route);
        SetCommand set = new SetCommand();
        simulationCommands.put(set.getKeyword(), set);
        StepCommand step = new StepCommand();
        simulationCommands.put(step.getKeyword(), step);
        VerbosityCommand verbosity = new VerbosityCommand();
        simulationCommands.put(verbosity.getKeyword(), verbosity);
        ExitCommand exit = new ExitCommand();
        simulationCommands.put(exit.getKeyword(), exit);
    }

    private <T> T getCommandFromPage(String command, Map<String, T> commandMap) {
        if (commandMap.containsKey(command)) {
            return commandMap.get(command);
        } else {
            out.println("Invalid command");
            return null;
        }
    }

    public static Pair<String, String[]> parseCommandLine(String line) {
        List<String> tokenList = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();
        boolean insideQuotes = false;

        for (char c : line.toCharArray()) {
            if (c == '\'') {
                currentToken.append(c);
                insideQuotes = !insideQuotes;
            } else if (c == ' ' && !insideQuotes) {
                if (!currentToken.isEmpty()) {
                    tokenList.add(currentToken.toString());
                    currentToken = new StringBuilder();
                }
            } else {
                currentToken.append(c);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("quotes not closed");
        }

        if (!currentToken.isEmpty()) {
            tokenList.add(currentToken.toString());
        }

        String[] parts = tokenList.toArray(new String[0]);

        if (parts.length == 0) {
            return new Pair<>("", new String[0]);
        }

        String commandName = parts[0];
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, parts.length - 1);
        return new Pair<>(commandName, args);
    }

    private void printSuccess(String message) {
        out.println("Success: " + message);
    }

    private void printFailed(String message) {
        out.println("Failed: " + message);
    }

    private void printInvalidSession() {
        out.println("Invalid session. Please log in again.");
        this.currentPage = CLICommandPage.USER_MANAGEMENT;
    }

    private void refreshStatePrintEvents(SimulationResponseDTO response) {
        this.data = response;

        if (!data.getEvents().isEmpty()) {
            for (String event : data.getEvents()) {
                out.println(event);
            }
        }
    }

    public void run() {
        Scanner scanner = new Scanner(in);

        while(true) {
            out.print((data != null && data.getData() != null
                    ? data.getData().getSequenceStepper().getTimestamp()
                    : "") + ">");

            String line = scanner.nextLine().trim();
            if(line.isEmpty()) {
                continue;
            } else if (line.trim().equals("help")) {
                showPageCommands(currentPage);
            } else {
                boolean commandExecuted = false;

                try {
                    Pair<String, String[]> parsedCommand = parseCommandLine(line);
                    String commandName = parsedCommand.getKey();
                    String[] args = parsedCommand.getValue();

                    // Initialize the latch to wait for response
                    responseLatch = new CountDownLatch(1);

                    // Get and execute commands according to current page

                    switch (currentPage) {
                        case USER_MANAGEMENT:
                            IUserManagementCLICommand uCMD = getCommandFromPage(commandName, userManagementCommands);
                            if (uCMD != null) {
                                commandExecuted = true;
                                if (uCMD instanceof RegisterCommand) {
                                    uCMD.execute(args, client, wrapCallback(new ResponseCallback<String>() {
                                        @Override
                                        public void onSuccess(String data) {
                                            printSuccess(data);
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            printFailed(errorMessage);
                                        }
                                    }));
                                } else if (uCMD instanceof LoginCommand) {
                                    uCMD.execute(args, client, wrapCallback(new ResponseCallback<String>() {
                                        @Override
                                        public void onSuccess(String data) {
                                            printSuccess(data + " logged in.");
                                            currentPage = CLICommandPage.PROGRESS_MANAGEMENT;
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            printFailed(errorMessage);
                                        }
                                    }));
                                }
                            }
                            break;

                        case PROGRESS_MANAGEMENT:
                            IProgressManagementCLICommand pCMD = getCommandFromPage(commandName, progressManagementCommands);
                            if (pCMD != null) {
                                commandExecuted = true;
                                if (pCMD instanceof CreateCommand) {
                                    pCMD.execute(args, client, wrapSessionedCallback(new SessionedResponseCallback<GameProgressSummaryDTO>() {
                                        @Override
                                        public void onSuccess(GameProgressSummaryDTO data) {
                                            printSuccess(data.getName() + " created.");
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            printFailed(errorMessage);
                                        }

                                        @Override
                                        public void onInvalidSession() {
                                            printInvalidSession();
                                        }
                                    }));
                                } else if (pCMD instanceof DeleteCommand) {
                                    pCMD.execute(args, client, wrapSessionedCallback(new SessionedResponseCallback<String>() {
                                        @Override
                                        public void onSuccess(String data) {
                                            printSuccess(data);
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            printFailed(errorMessage);
                                        }

                                        @Override
                                        public void onInvalidSession() {
                                            printInvalidSession();
                                        }
                                    }));
                                } else if (pCMD instanceof InitJsonNamesCommand) {
                                    pCMD.execute(args, client, wrapSessionedCallback(new SessionedResponseCallback<List<String>>() {
                                        @Override
                                        public void onSuccess(List<String> data) {
                                            out.println(String.join(", ", data));
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            printFailed(errorMessage);
                                        }

                                        @Override
                                        public void onInvalidSession() {
                                            printInvalidSession();
                                        }
                                    }));
                                } else if (pCMD instanceof ListCommand) {
                                    pCMD.execute(args, client, wrapSessionedCallback(new SessionedResponseCallback<List<GameProgressSummaryDTO>>() {
                                        @Override
                                        public void onSuccess(List<GameProgressSummaryDTO> data) {
                                            printSuccess(data.size() + " progress(es) found.");
                                            for (GameProgressSummaryDTO progress : data) {
                                                out.println("  " + progress.getName());
                                            }
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            printFailed(errorMessage);
                                        }

                                        @Override
                                        public void onInvalidSession() {
                                            printInvalidSession();
                                        }
                                    }));
                                } else if (pCMD instanceof SelectCommand) {
                                    pCMD.execute(args, client, wrapSessionedCallback(new SessionedResponseCallback<Long>() {
                                        @Override
                                        public void onSuccess(Long data) {
                                            currentProgressID = data;
                                            printSuccess("Loading progress...");
                                            // Create a new latch for the getCurrentState call
                                            CountDownLatch stateLatch = new CountDownLatch(1);
                                            client.getCurrentState(currentProgressID, new SimulationResponseCallback() {
                                                @Override
                                                public void onSuccess(SimulationResponseDTO response) {
                                                    refreshStatePrintEvents(response);
                                                    currentPage = CLICommandPage.SIMULATION;
                                                    stateLatch.countDown();
                                                }

                                                @Override
                                                public void onError(String errorMessage) {
                                                    printFailed(errorMessage);
                                                    stateLatch.countDown();
                                                }

                                                @Override
                                                public void onInvalidSession() {
                                                    printInvalidSession();
                                                    stateLatch.countDown();
                                                }
                                            });

                                            // Wait for the state to load
                                            try {
                                                stateLatch.await();
                                            } catch (InterruptedException e) {
                                                Thread.currentThread().interrupt();
                                                out.println("Command interrupted");
                                            }
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            printFailed(errorMessage);
                                        }

                                        @Override
                                        public void onInvalidSession() {
                                            printInvalidSession();
                                        }
                                    }));
                                }
                            }
                            break;

                        case SIMULATION:
                            ISimulationCLICommand sCMD = getCommandFromPage(commandName, simulationCommands);
                            if (sCMD != null) {
                                commandExecuted = true;
                                if (sCMD instanceof StepCommand) {
                                    sCMD.execute(args, client, currentProgressID, wrapSimulationCallback(new SimulationResponseCallback() {
                                        @Override
                                        public void onInvalidSession() {
                                            printInvalidSession();
                                        }

                                        @Override
                                        public void onSuccess(SimulationResponseDTO data) {
                                            refreshStatePrintEvents(data);
                                            if (!data.getStepStatus().getCanStep()) {
                                                out.println("Cannot step: " + data.getStepStatus().getStatus());
                                            }
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            printFailed(errorMessage);
                                        }
                                    }));
                                } else if (sCMD instanceof ExitCommand) {
                                    sCMD.execute(args, client, currentProgressID, wrapSimulationCallback(new SimulationResponseCallback() {
                                        private void cleanSessionGoBackToProgress() {
                                            out.println("Session closed. Going back to progress management.");
                                            data = null;
                                            currentPage = CLICommandPage.PROGRESS_MANAGEMENT;
                                            currentProgressID = null;
                                        }

                                        @Override
                                        public void onInvalidSession() {
                                            cleanSessionGoBackToProgress();
                                        }

                                        @Override
                                        public void onSuccess(SimulationResponseDTO data) {
                                            cleanSessionGoBackToProgress();
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            cleanSessionGoBackToProgress();
                                        }
                                    }));
                                } else {
                                    sCMD.execute(args, client, currentProgressID, wrapSimulationCallback(baseSimulationCallback));
                                }
                            }
                            break;
                    }
                } catch (Exception ex) {
                    out.println("Command error: " + ex.getMessage());
                    commandExecuted = false;
                }

                // If command not valid then release lock directly
                if (!commandExecuted) {
                    responseLatch.countDown();
                }

                // Wait for the lock (response) before accepting next command
                try {
                    responseLatch.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public StreamCLI(InputStream in, PrintStream out, NetworkClient client) {
        this.in = in;
        this.out = out;
        this.client = client;
        loadCommands();
    }
}
