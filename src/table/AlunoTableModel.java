package table;

import model.Aluno;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class AlunoTableModel extends AbstractTableModel {
    private final String[] cols = {"ID", "Nome"};
    private final List<Aluno> data;

    public AlunoTableModel(List<Aluno> data) {
        this.data = data;
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int col) { return cols[col]; }
    @Override public Object getValueAt(int rowIndex, int columnIndex) {
        Aluno a = data.get(rowIndex);
        return (columnIndex == 0) ? a.id : a.nome;
    }

    public Aluno getAt(int row) { return data.get(row); }
}
