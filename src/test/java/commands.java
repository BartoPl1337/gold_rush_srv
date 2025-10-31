import edu.io.net.Command;

record MsgCmd(String msg) implements Command {}
record EchoCmd(String msg) implements Command {}
