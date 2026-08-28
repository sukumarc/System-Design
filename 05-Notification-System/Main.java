public class Main {

    public interface Notification {
        void send();
    }

    public static class Email implements Notification {
        private final String mailID;
        private final String msg;

        public Email(String mailID, String msg) {
            this.mailID = mailID;
            this.msg = msg;
        }

        @Override
        public void send() {
            System.out.println("Sending email message to = " + mailID + " " + msg);
        }
    }

    public static class Text implements Notification {
        private final long mobNumber;
        private final String msg;

        public Text(long mobNumber, String msg) {
            this.mobNumber = mobNumber;
            this.msg = msg;
        }

        @Override
        public void send() {
            System.out.println("Sending text sms to = " + mobNumber + " " + msg);
        }
    }

    public static class Push implements Notification {
        private final String mobIP;
        private final String msg;

        public Push(String mobIP, String msg) {
            this.mobIP = mobIP;
            this.msg = msg;
        }

        @Override
        public void send() {
            System.out.println("Sending push notification to = " + mobIP + " " + msg);
        }
    }

    public static void main(String[] args) {
        Notification text = new Text(9123664918L, "this is a text SMS");
        Notification mail = new Email("sukumar@gmail.com", "this is a reminder mail");
        Notification push = new Push("localhost", "this is a push notification");

        text.send();
        mail.send();
        push.send();
    }
}
