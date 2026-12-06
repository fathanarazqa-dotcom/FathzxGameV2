package id.fathzx.os.shell;
interface IFpsShell {
    void destroy() = 16777114;
    String exec(in String[] args) = 1;
}
