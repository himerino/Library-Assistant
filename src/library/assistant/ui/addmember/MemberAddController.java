package library.assistant.ui.addmember;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXTextField;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

// MODIFICADO: Imports para LSP, SRP, DIP
import library.assistant.ui.base.BaseController; // AÑADIDO
import library.assistant.ui.listmember.MemberListController.Member;
import library.assistant.util.AlertMaker;
import library.assistant.repository.MemberRepository;
import library.assistant.service.ServiceLocator;

// MODIFICADO: Extiende BaseController (LSP)
public class MemberAddController extends BaseController implements Initializable {

    @FXML private JFXTextField name;
    @FXML private JFXTextField id;
    @FXML private JFXTextField mobile;
    @FXML private JFXTextField email;
    @FXML private JFXButton saveButton;
    @FXML private JFXButton cancelButton; // FXML lo conectará al método cancel() de la clase base
    @FXML private AnchorPane rootPane;
    
    // Dependencias (SRP/DIP)
    private MemberRepository memberRepository;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.memberRepository = ServiceLocator.getMemberRepository();
    }

    @FXML
    private void addMember(ActionEvent event) {
        String mName = name.getText();
        String mID = id.getText();
        String mMobile = mobile.getText();
        String mEmail = email.getText();

        if (mID.isEmpty() || mName.isEmpty() || mMobile.isEmpty() || mEmail.isEmpty()) {
            AlertMaker.showErrorMessage("Error", "Please fill all fields");
            return;
        }

        Member member = new Member(mID, mName, mMobile, mEmail);

        if (isInEditMode) { // 'isInEditMode' es heredado
            handleUpdateMember(member, event);
            return;
        }

        if (memberRepository.addMember(member)) {
            AlertMaker.showSimpleAlert("Success", "Member added successfully");
            getStage(event).close(); // Llama al método heredado
        } else {
            AlertMaker.showErrorMessage("Failed", "Failed to add member");
        }
    }
    
    private void handleUpdateMember(Member member, ActionEvent event) {
        if (memberRepository.updateMember(member)) {
            AlertMaker.showSimpleAlert("Success", "Member updated successfully");
            getStage(event).close(); // Llama al método heredado
        } else {
            AlertMaker.showErrorMessage("Failed", "Failed to update member");
        }
    }

    /**
     * MODIFICADO: Implementa el método abstracto de la clase base (LSP)
     */
    @Override
    public void inflateUI(Object entity) {
        // Comprobación de tipo requerida por LSP
        if (!(entity instanceof Member)) {
            throw new IllegalArgumentException("Tipo de entidad incorrecto: se esperaba Member.");
        }
        
        Member member = (Member) entity;
        name.setText(member.getName());
        id.setText(member.getId());
        mobile.setText(member.getMobile());
        email.setText(member.getEmail());
        id.setEditable(false);
        isInEditMode = true; // 'isInEditMode' es heredado
    }
}