/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.iesalandalus.ejemploclasecomponente;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

/**
 *
 * @author jose
 */
public class PanelModoFiltroEditor extends JPanel{
    
    private final JRadioButton rbContiene;
    private final JRadioButton rbEmpiezaPor;
    private final JRadioButton rbTermina;
    private final JRadioButton rbExacto;

    public PanelModoFiltroEditor() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        JLabel lblTitulo = new JLabel("Seleccione el tipo de búsqueda para erl filtro:");
        
        JPanel panelOpciones = new JPanel(new GridLayout(4,1,5,5));
        rbContiene = new JRadioButton(CampoFiltroBean.MODO_CONTIENE + "(cualquier parte del texto)",true);
        rbEmpiezaPor = new JRadioButton(CampoFiltroBean.MODO_EMPIEZA_POR + "(al inicio del texto)",true);
        rbTermina = new JRadioButton(CampoFiltroBean.MODO_TERMINA_EN + "(al final del texto)",true);
        rbExacto = new JRadioButton(CampoFiltroBean.MODO_EXACTO + "(coinciden completamente)",true);
        
        ButtonGroup grupo = new ButtonGroup();
        
        grupo.add(rbContiene);
        grupo.add(rbEmpiezaPor);
        grupo.add(rbTermina);
        grupo.add(rbExacto);
        
        panelOpciones.add(rbContiene);
        panelOpciones.add(rbEmpiezaPor);
        panelOpciones.add(rbTermina);
        panelOpciones.add(rbExacto);
        
        add(panelOpciones, BorderLayout.CENTER);
    }
    
    public String getModoSeleccionado(){
        if (rbEmpiezaPor.isSelected())
            return CampoFiltroBean.MODO_EMPIEZA_POR;
        if (rbTermina.isSelected())
            return CampoFiltroBean.MODO_TERMINA_EN;
        if (rbExacto.isSelected())
            return CampoFiltroBean.MODO_EXACTO;
        return CampoFiltroBean.MODO_CONTIENE;
    }
    
    public void setModoSeleccionado(String modo){
        if (null == modo)
            rbContiene.setSelected(true);
        else switch (modo) {
            case CampoFiltroBean.MODO_EMPIEZA_POR -> rbEmpiezaPor.setSelected(true);
            case CampoFiltroBean.MODO_TERMINA_EN -> rbTermina.setSelected(true);
            case CampoFiltroBean.MODO_EXACTO -> rbExacto.setSelected(true);
            default -> rbContiene.setSelected(true);
        }
    }
}
