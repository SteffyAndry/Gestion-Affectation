package util;

import model.Affectation;
import model.Employe;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public class EmailSender {
    public static void sendNotification(Employe employe, Affectation affectation) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("ainaraotosamy@gmail.com", "xqkv afpl sfgg wfub");
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress("ainaraotosamy@gmail.com"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(employe.getMail()));
        message.setSubject("Notification d'affectation");
        message.setText("Cher(e) " + employe.getCivilite() + " " + employe.getNom() + " " + employe.getPrenom() + ",\n\n" +
            "Nous avons le plaisir de vous informer que vous êtes officiellement affecté(e) à partir du " +
            affectation.getDatePriseService().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "Cette décision s’inscrit dans le cadre de l’organisation de nos services et vise à renforcer l’efficacité de nos équipes. Nous comptons sur votre professionnalisme habituel pour réussir dans cette nouvelle mission.\n" +
"\n" +
"Nous restons à votre disposition pour toute information complémentaire.\n" +
"\n" +
"Cordialement,.");

        Transport.send(message);
    }
}