package Thread;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ImplementacaoFilaThread extends Thread {
    private static final BlockingQueue<ObjetoFilaThread> FILA = new LinkedBlockingQueue<>();

    public static void add(ObjetoFilaThread objetoFilaThread) {
        FILA.add(objetoFilaThread);
    }

    @Override
    public void run() {
        System.out.println("Fila rodando...");
        try {
            while (!isInterrupted()) {
                ObjetoFilaThread objeto = FILA.take();
                System.out.println("-----------------------");
                System.out.println(objeto.getEmail());
                System.out.println(objeto.getNome());
                Thread.sleep(100);
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
