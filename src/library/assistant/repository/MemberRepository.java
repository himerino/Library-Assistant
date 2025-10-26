package library.assistant.repository;

import java.sql.ResultSet;
import java.util.List;
import library.assistant.ui.listmember.MemberListController.Member;

// ISP: Interfaz segregada solo para operaciones de Miembros
public interface MemberRepository {
    boolean addMember(Member member);
    boolean deleteMember(Member member);
    boolean updateMember(Member member);
    Member findMemberById(String id);
    List<Member> findAllMembers();
    ResultSet getMemberData(String query);
}

