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

import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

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

    private SimulationResponseCallback simulationCallback = new SimulationResponseCallback() {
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
    }

    private <T> T getCommandFromPage(String command, Map<String, T> commandMap) {
        if (commandMap.containsKey(command)) {
            return commandMap.get(command);
        } else {
            out.println("Command not found");
            return null;
        }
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
            }

            String[] parts = line.split(" +");
            String commandName = parts[0];
            String[] args = new String[parts.length - 1];
            System.arraycopy(parts, 1, args, 0, parts.length - 1);

            switch (currentPage) {
                case USER_MANAGEMENT:
                    IUserManagementCLICommand uCMD = getCommandFromPage(commandName, userManagementCommands);
                    if (uCMD instanceof RegisterCommand) {
                        uCMD.execute(args, client, new ResponseCallback<String>() {
                            @Override
                            public void onSuccess(String data) {
                                printSuccess(data);
                            }

                            @Override
                            public void onError(String errorMessage) {
                                printFailed(errorMessage);
                            }
                        });
                    } else if (uCMD instanceof LoginCommand) {
                        uCMD.execute(args, client, new ResponseCallback<String>() {
                            @Override
                            public void onSuccess(String data) {
                                printSuccess(data + " logged in.");
                                currentPage = CLICommandPage.PROGRESS_MANAGEMENT;
                            }

                            @Override
                            public void onError(String errorMessage) {
                                printFailed(errorMessage);
                            }
                        });
                    }
                    break;

                case PROGRESS_MANAGEMENT:
                    IProgressManagementCLICommand pCMD = progressManagementCommands.get(commandName);
                    if (pCMD instanceof CreateCommand) {
                        pCMD.execute(args, client, new SessionedResponseCallback<GameProgressSummaryDTO>() {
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
                        });
                    } else if (pCMD instanceof DeleteCommand) {
                        pCMD.execute(args, client, new SessionedResponseCallback<String>() {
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
                        });
                    } else if (pCMD instanceof InitJsonNamesCommand) {
                        pCMD.execute(args, client, new SessionedResponseCallback<List<String>>() {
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
                        });
                    } else if (pCMD instanceof ListCommand) {
                        pCMD.execute(args, client, new SessionedResponseCallback<List<GameProgressSummaryDTO>>() {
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
                        });
                    } else if (pCMD instanceof SelectCommand) {
                        pCMD.execute(args, client, new SessionedResponseCallback<Long>() {
                            @Override
                            public void onSuccess(Long data) {
                                currentProgressID = data;
                                printSuccess("Loading progress...");
                                client.getCurrentState(currentProgressID, simulationCallback);
                                currentPage = CLICommandPage.SIMULATION;
                            }

                            @Override
                            public void onError(String errorMessage) {
                                printFailed(errorMessage);
                            }

                            @Override
                            public void onInvalidSession() {
                                printInvalidSession();
                            }
                        });
                    }
                    break;

                case SIMULATION:
                    ISimulationCLICommand sCMD = simulationCommands.get(commandName);
                    if (sCMD instanceof StepCommand) {
                        sCMD.execute(parts, client, currentProgressID, new SimulationResponseCallback() {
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
                        });
                    } else {
                        sCMD.execute(parts, client, currentProgressID, simulationCallback);
                    }
                    break;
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
