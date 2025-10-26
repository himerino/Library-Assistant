package library.assistant.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import library.assistant.database.DatabaseHandler;
import library.assistant.ui.listmember.MemberListController.Member;

// SRP: Implementación CONCRETA solo para Miembros
public class MemberRepositoryImpl implements MemberRepository {

    private final DatabaseHandler dbHandler;
    private final Connection conn;

    public MemberRepositoryImpl() {
        this.dbHandler = DatabaseHandler.getInstance();
        this.conn = dbHandler.getConnection();
    }
    
    @Override
    public ResultSet getMemberData(String query) {
        return dbHandler.execQuery(query);
    }
    
    @Override
    public boolean addMember(Member member) {
        String qu = "INSERT INTO MEMBER VALUES ("
                + "'" + member.getId() + "',"
                + "'" + member.getName() + "',"
                + "'" + member.getMobile() + "',"
                + "'" + member.getEmail() + "'"
                + ")";
        return dbHandler.execAction(qu);
    }

    @Override
    public boolean deleteMember(Member member) {
        String deleteStatement = "DELETE FROM MEMBER WHERE ID = ?";
         try (PreparedStatement stmt = conn.prepareStatement(deleteStatement)) {
            stmt.setString(1, member.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            Logger.getLogger(MemberRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    @Override
    public boolean updateMember(Member member) {
        String update = "UPDATE MEMBER SET NAME=?, MOBILE=?, EMAIL=? WHERE ID=?";
        try (PreparedStatement stmt = conn.prepareStatement(update)) {
            stmt.setString(1, member.getName());
            stmt.setString(2, member.getMobile());
            stmt.setString(3, member.getEmail());
            stmt.setString(4, member.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            Logger.getLogger(MemberRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    @Override
    public Member findMemberById(String id) {
        String qu = "SELECT * FROM MEMBER WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(qu)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Member(
                        rs.getString("id"), 
                        rs.getString("name"), 
                        rs.getString("mobile"), 
                        rs.getString("email")
                );
            }
        } catch (SQLException ex) {
            Logger.getLogger(MemberRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    @Override
    public List<Member> findAllMembers() {
         List<Member> list = new ArrayList<>();
        String qu = "SELECT * FROM MEMBER";
        try (ResultSet rs = dbHandler.execQuery(qu)) {
            while (rs.next()) {
                list.add(new Member(
                        rs.getString("id"), 
                        rs.getString("name"), 
                        rs.getString("mobile"), 
                        rs.getString("email")
                ));
            }
        } catch (SQLException ex) {
            Logger.getLogger(MemberRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return list;
    }
}
