import edu.io.net.command.Command;

class MsgCmd extends Command {
    private final String msg;
    public MsgCmd(String msg) {
        super(1);
        this.msg = msg;
    }
    public String msg()  {
        return msg;
    }
}
class EchoCmd extends Command {
    private final String msg;
    public EchoCmd(String msg) {
        this(1, msg);
    }
    public EchoCmd(long id, String msg) {
        super(id);
        this.msg = msg;
    }
    public String msg()  {
        return msg;
    }}
