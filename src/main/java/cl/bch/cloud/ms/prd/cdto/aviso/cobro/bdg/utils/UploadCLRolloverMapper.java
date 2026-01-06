package cl.bch.cloud.ms.prd.cdto.aviso.cobro.bdg.utils;

import cl.bch.cloud.ms.core.creditos.utils.DateUtils;
import cl.bch.cloud.ms.core.creditos.utils.StringUtils;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.bdg.dtos.DefaultHeaderDTO;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.bdg.dtos.IngresarAvisoCobroBGRqRequestDTO;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.bdg.dtos.IngresoAvisoCobroBGRequestDTO;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.bdg.dtos.RequestHeaderDTO;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.CREATEMANUALROLLOVERFSFSREQ;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.FCUBSHEADERType;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.OnlineCalcFullType;
import cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.QUERYONLINECALCIOFSRES;

import javax.xml.datatype.XMLGregorianCalendar;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.AccountRoll;
import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.AccountRoll.DrollSettlements;
import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.AccountRoll.RollComponents;
import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.ChgComp;
import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.ChgComp.ChgSch;
import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.Components;
import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.Components.CompSch;
import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.EffecDate;
import static cl.bch.cloud.ms.prd.cdto.aviso.cobro.ws.FCUBSCLService.ManualRolloverFullType.EffecDate.UdeVals;

public class UploadCLRolloverMapper {

    private static final String HEADER_OPERATION = "CreateManualRollover";
    private static final String PAYMTMODE = "ACC";
    private static final String STTLCCY = "CLP";
    private static final String INTEREST_RATE = "INTEREST_RATE";
    public static final String MAINT_INT = "MAIN_INT";
    public static final String INT_PENAL = "INT_PENAL";
    public static final String EMPTY = "";

    private static final List<String> listaToBoleta= Arrays.asList("9206","9220");

    private UploadCLRolloverMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CREATEMANUALROLLOVERFSFSREQ output(
            QUERYONLINECALCIOFSRES queryOnlineCalcResponse,
            IngresoAvisoCobroBGRequestDTO request,
            RequestHeaderDTO headers
    ) {
        final CREATEMANUALROLLOVERFSFSREQ coreRequest = new CREATEMANUALROLLOVERFSFSREQ();
        coreRequest.setFCUBSBODY(mapBody(queryOnlineCalcResponse, request.getIngresarAvisoCobroBGRq()));
        coreRequest.setFCUBSHEADER(mapHeader(headers));
        return coreRequest;
    }

    private static FCUBSHEADERType mapHeader(
            RequestHeaderDTO headers
    ) {
        final FCUBSHEADERType typeHeader = new FCUBSHEADERType();
        DefaultHeaderDTO defaultHeaderDTO = new DefaultHeaderDTO();
        defaultHeaderDTO.setIdTransaccion(headers.getIdTransaccionNegocio());
        defaultHeaderDTO.setIdCanal(headers.getIdCanal());
        defaultHeaderDTO.setOperacion(HEADER_OPERATION);
        defaultHeaderDTO.setUser(headers.getUsuario());
        FCUBDefaultHeaders.setDefaultHeaders(
                typeHeader,
                defaultHeaderDTO
        );
        typeHeader.setENTITY("ENTITY_ID1");
        typeHeader.setMODULEID("CL");
        return typeHeader;
    }

    private static CREATEMANUALROLLOVERFSFSREQ.FCUBSBODY mapBody(
            QUERYONLINECALCIOFSRES queryOnlineCalcResponse,
            IngresarAvisoCobroBGRqRequestDTO request
    ) {
        CREATEMANUALROLLOVERFSFSREQ.FCUBSBODY bodyCore = new CREATEMANUALROLLOVERFSFSREQ.FCUBSBODY();
        ManualRolloverFullType queryType = new ManualRolloverFullType();
        OnlineCalcFullType response =
                queryOnlineCalcResponse.getFCUBSBODY().getQUERYONLINECALCFull();

        bodyCore.setAccountMasterFull(queryType);
        queryType.setBRN(response.getONLINECALCDET().getBRN());
        queryType.setPROD(response.getONLINECALCDET().getPRD());
        queryType.setALTACCNO(request.getCredito().getNumeroCredito());
        queryType.setCUSTID(response.getONLINECALCDET().getCUSTID());
        queryType.setBOOKDT(getToXMLDate(request.getCredito().getFechaOperacion()));
        queryType.setVALDT(response.getONLINECALCDET().getVALDT());
        queryType.setMATDT(getToXMLDate(request.getCredito().getFechaVencimientoNueva()));
        queryType.setCCY(STTLCCY);
        queryType.setACCNO(response.getONLINECALCDET().getACCNO());
        queryType.setAUTHSTATS("A");
        queryType.setDRPAYMODE(PAYMTMODE);
        queryType.setCRPAYMODE(PAYMTMODE);
        queryType.setEXECUTIONDT(getToXMLDate(request.getCredito().getFechaOperacion()));
        queryType.setCRPRODAC(request.getCredito().getCuentaCorriente());
        queryType.setDRPRODAC(request.getCredito().getCuentaCorriente());
        queryType.setDRACCBRN(request.getCredito().getOficinaCuentaCorriente());
        queryType.setCRACCBRN(request.getCredito().getOficinaCuentaCorriente());

        //Effect-Date
        EffecDate effecDate = new EffecDate();
        effecDate.setEFFDT(getToXMLDate(request.getCredito().getFechaOperacion()));
        UdeVals udeVal1 = new UdeVals();
        udeVal1.setUDEID(INTEREST_RATE);
        udeVal1.setUDEVAL(getBigDecimal(request.getCredito().getValorTasa()));
        udeVal1.setRATECODE(EMPTY);
        udeVal1.setCODEUSAGE(EMPTY);
        udeVal1.setRESOLVEDVAL(getBigDecimal(EMPTY));
        UdeVals udeVal2 = new UdeVals();
        udeVal2.setUDEID("MTO_NOTARIO");
        udeVal2.setUDEVAL(getBigDecimal("0")); //pendiente campo como request
        udeVal2.setRATECODE(EMPTY);
        udeVal2.setCODEUSAGE(EMPTY);
        UdeVals udeVal3 = new UdeVals();
        udeVal3.setUDEID("MTO_REC_COB");
        udeVal3.setUDEVAL(getBigDecimal("0"));
        udeVal3.setRATECODE(EMPTY);
        udeVal3.setCODEUSAGE(EMPTY);
        UdeVals udeVal4 = new UdeVals();
        udeVal4.setUDEID("MTO_SEGURO");
        udeVal4.setUDEVAL(getBigDecimal("0"));
        udeVal4.setRATECODE(EMPTY);
        udeVal4.setCODEUSAGE(EMPTY);
        UdeVals udeVal5 = new UdeVals();
        udeVal5.setUDEID("PENAL_MCR_RATE");
        udeVal5.setUDEVAL(getBigDecimal("0"));
        udeVal5.setRATECODE(EMPTY);
        udeVal5.setCODEUSAGE(EMPTY);

        UdeVals udeVal6 = new UdeVals();
        //para TO 9206,9220 se mapean TAG TAX_PURPOSE y TAX_RATE - 9221 NO HACE NADA
        if(listaToBoleta.contains(response.getONLINECALCDET().getPRD())){
            udeVal6.setUDEID("TAX_PURPOSE");
            udeVal6.setUDEVAL(getBigDecimal("1"));
            udeVal6.setRESOLVEDVAL(getBigDecimal("0"));
            //se elimina TAX_RATE ya que si es diferente a 0.8 (Valor en duro) XML falla
        }

        List<UdeVals> udeValsList = Arrays.asList(udeVal1, udeVal2, udeVal3, udeVal4, udeVal5, udeVal6);
        effecDate.getUdeVals().addAll(udeValsList);
        queryType.getEffecDate().add(effecDate);

        //Components1 - MAINT_INT
        Components components1 = new Components();
        components1.setCOMPNAME(MAINT_INT);
        components1.setSPLINT(EMPTY);
        components1.setSETTLCCY(STTLCCY);
        //compSch1
        CompSch compSch1 = new CompSch();
        compSch1.setUNIT(request.getCredito().getComponenteCuotas().getPeriodicidad());
        compSch1.setFIRSTDUEDT(getToXMLDate(request.getCredito().getFechaPrimerVencimientoNueva()));
        compSch1.setFREQ(getBigDecimal(request.getCredito().getComponenteCuotas().getFrecuencia()));
        compSch1.setFORMULANAME("FRM_1");
        compSch1.setSCHTYP("P");
        compSch1.setSCHFLG("N");

        //compSch1 Bullet main_int
        CompSch compSch1Bullet = new CompSch();
        compSch1Bullet.setUNIT("B");
        compSch1Bullet.setFIRSTDUEDT(getToXMLDate(request.getCredito().getFechaVencimientoOriginal()));
        compSch1Bullet.setFREQ(BigDecimal.ONE);
        compSch1Bullet.setFORMULANAME("FRM_1");
        compSch1Bullet.setSCHTYP("P");
        compSch1Bullet.setSCHFLG("N");

        List<CompSch> compSches = Arrays.asList(compSch1,compSch1Bullet);
        components1.getCompSch().addAll(compSches);
        queryType.getComponents().add(components1);

        //obtener CLCOMP_ONLINE_CALC principal
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> onlinecalcdet = getClcomponlinecalc(response);

        //Components2 - PRINCIPAL
        Components components2 = new Components();
        components2.setCOMPNAME("PRINCIPAL");
        components2.setSPLINT(EMPTY);
        components2.setSETTLCCY(STTLCCY);
        //compSch2
        CompSch compSch2 = new CompSch();
        compSch2.setUNIT("D");
        if (onlinecalcdet.isPresent()) {
            compSch2.setAMT(onlinecalcdet.get().getAMTDUE().add(onlinecalcdet.get().
                    getAMTOVDUE().add(onlinecalcdet.get().getAMTNOTDUE())));
        }
        compSch2.setFIRSTDUEDT(getToXMLDate(request.getCredito().getFechaOperacion()));
        compSch2.setFREQ(BigDecimal.ONE);
        compSch2.setNOOFSCH(BigDecimal.ONE);
        compSch2.setSCHTYP("D");
        compSch2.setSCHFLG("N");
        //compSch3
        CompSch compSch3 = new CompSch();
        compSch3.setUNIT("B");
        compSch3.setFIRSTDUEDT(getToXMLDate(request.getCredito().getFechaVencimientoNueva()));
        compSch3.setFREQ(getBigDecimal("1"));
        compSch3.setNOOFSCH(getBigDecimal("1"));
        compSch3.setSCHTYP("P");
        compSch3.setSCHFLG("N");
        if (onlinecalcdet.isPresent()) {
            compSch3.setAMT(onlinecalcdet.get().getAMTDUE().add(onlinecalcdet.get().
                    getAMTOVDUE().add(onlinecalcdet.get().getAMTNOTDUE())));
        }
        List<CompSch> compSches2 = Arrays.asList(compSch2, compSch3);
        components2.getCompSch().addAll(compSches2);
        queryType.getComponents().add(components2);

        //ChgComp
        ChgComp chgComp = new ChgComp();
        chgComp.setDRPAYMODE(PAYMTMODE);
        chgComp.setCRPAYMODE(PAYMTMODE);
        chgComp.setDRACCBRN(request.getCredito().getOficinaCuentaCorriente());
        chgComp.setCRACCBRN(request.getCredito().getOficinaCuentaCorriente());
        chgComp.setDRPRODAC(request.getCredito().getCuentaCorriente());
        chgComp.setCRPRODAC(request.getCredito().getCuentaCorriente());
        chgComp.setCOMPCHGCCY(EMPTY);
        ChgSch chgSch = new ChgSch();
        chgSch.setCAPITALIZED(EMPTY);
        chgComp.getChgSch().add(chgSch);
        queryType.getChgComp().add(chgComp);

        //AccountRoll
        AccountRoll accountRoll = new AccountRoll();
        accountRoll.setEXECUTIONDATE(getToXMLDate(request.getCredito().getFechaOperacion()));
        accountRoll.setVALUEDATE(getToXMLDate(request.getCredito().getFechaOperacion()));
        accountRoll.setPRODUCTCODE(response.getONLINECALCDET().getPRD());
        accountRoll.setCUSTOMERID(response.getONLINECALCDET().getCUSTID());
        accountRoll.setCURRENCY(STTLCCY);
        //RollComponents
        RollComponents rollComponents1 = new RollComponents();
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> intPenalResponse =
                getClcomponlinecalcIntPenal(response);
        rollcomponentIntPenal(rollComponents1, intPenalResponse);
        RollComponents rollComponents2 = new RollComponents();
        rollComponents2.setCOMPONENTNAME(MAINT_INT);
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> mainIntResponse =
                getClcomponlinecalcMainInt(response);
        rollcomponenteMainInt(rollComponents2, mainIntResponse);


        //se condiciona IMP_NORM si es TO es 9206 - posible vuelta atras de fix
        //TO original 9206
        RollComponents rollComponents3 = new RollComponents();
        if("9206".equals(response.getONLINECALCDET().getPRD())){
            rollComponents3.setCOMPONENTNAME("IMP_NORM");
            rollComponents3.setAMOUNTOUTSTANDING(BigDecimal.ZERO);
        }

        //NO lleva ROLL COMPONENTE DE NOTARIO - JIRA UVFL-2059

        //orden rollcomponente Primero IMP_NORM
        List<RollComponents> rollComponentsList = Arrays.asList(rollComponents3,rollComponents1, rollComponents2);
        accountRoll.getRollComponents().addAll(rollComponentsList);
        queryType.setAccountRoll(accountRoll);
        //DrollSettlements
        DrollSettlements drollSettlements = new DrollSettlements();
        drollSettlements.setPAYMENTMODE(PAYMTMODE);
        drollSettlements.setSTTLCCY(STTLCCY);
        if ("CLF".equalsIgnoreCase(response.getONLINECALCDET().getCCY())) {
            drollSettlements.setAMTSETTL(getAMTSETTLCLF(response.getONLINECALCDET().getCLCOMPONLINECALC()));
        } else {
            drollSettlements.setAMTSETTL(getAMTSETTLCLP(response.getONLINECALCDET().getCLCOMPONLINECALC()));
        }
        drollSettlements.setEXCHANGERATE(getBigDecimal("1"));
        drollSettlements.setSTTLBRN(request.getCredito().getOficinaCuentaCorriente());
        drollSettlements.setSTTLACC(request.getCredito().getCuentaCorriente());
        queryType.getAccountRoll().getDrollSettlements().add(drollSettlements);
        return bodyCore;
    }

    private static void rollcomponenteMainInt(RollComponents rollComponents2,
                                              Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC>
                                                      mainIntResponse) {
        if (mainIntResponse.isPresent()) {
            BigDecimal amtDue = mainIntResponse.get().getAMTDUE() != null ? mainIntResponse.get().getAMTDUE()
                    : BigDecimal.ZERO;
            BigDecimal amtOvdDue = mainIntResponse.get().getAMTOVDUE() != null ? mainIntResponse.get().getAMTOVDUE()
                    : BigDecimal.ZERO;
            rollComponents2.setLIQDTNAMT(amtDue.add(amtOvdDue));
        }
    }

    private static void rollcomponentIntPenal(RollComponents rollComponents1,
                                              Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC>
                                                      intPenalResponse) {
        if (intPenalResponse.isPresent()) {
            rollComponents1.setCOMPONENTNAME(INT_PENAL);
            BigDecimal amtdueIntPenal = intPenalResponse.get().getAMTDUE()!= null ? intPenalResponse.get().getAMTDUE()
                    :BigDecimal.ZERO;
            BigDecimal amtOvIntPenal = intPenalResponse.get().getAMTOVDUE() != null ?
                    intPenalResponse.get().getAMTOVDUE()
                    : BigDecimal.ZERO;
            rollComponents1.setLIQDTNAMT(amtdueIntPenal.add(amtOvIntPenal));
        }
    }

    private static Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> getClcomponlinecalc(
            OnlineCalcFullType response) {
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> onlinecalcdet = response.getONLINECALCDET()
                .getCLCOMPONLINECALC()
                .stream()
                .filter(p -> "PRINCIPAL".equalsIgnoreCase(p.getCOMPNAME())).findFirst();
        return onlinecalcdet;
    }

    private static Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> getClcomponlinecalcMainInt(
            OnlineCalcFullType response) {
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> onlinecalcdet = response.getONLINECALCDET()
                .getCLCOMPONLINECALC()
                .stream()
                .filter(p -> MAINT_INT.equalsIgnoreCase(p.getCOMPNAME())).findFirst();
        return onlinecalcdet;
    }

    private static Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> getClcomponlinecalcIntPenal(
            OnlineCalcFullType response) {
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> onlinecalcdet = response.getONLINECALCDET()
                .getCLCOMPONLINECALC()
                .stream()
                .filter(p -> "INT_PENAL".equalsIgnoreCase(p.getCOMPNAME())).findFirst();
        return onlinecalcdet;
    }

    private static XMLGregorianCalendar getToXMLDate(String value) {
        return DateUtils.parseToXMLDate(value, DateUtils.FORMAT_YEAR_MONTH_DAY_DASH);
    }

    private static BigDecimal getBigDecimal(String value) {
        return StringUtils.stringToBigDecimal(StringUtils.objectToString(value, null), null);
    }

    private static BigDecimal getAMTSETTLCLP(List<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> list) {
        BigDecimal result;
        BigDecimal int_amtdue = BigDecimal.ZERO;
        BigDecimal int_amtvodue = BigDecimal.ZERO;
        BigDecimal mat_amtdue = BigDecimal.ZERO;
        BigDecimal mat_amtvodue = BigDecimal.ZERO;
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> clcomponlinecalc = list.stream()
                .filter(p -> "INT_PENAL".equalsIgnoreCase(p.getCOMPNAME())).findFirst();
        if (clcomponlinecalc.isPresent()) {
            int_amtdue = clcomponlinecalc.get().getAMTDUE();
            int_amtvodue = clcomponlinecalc.get().getAMTOVDUE();
        }
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> clcomponlinecalc2 = list.stream()
                .filter(p -> "MAIN_INT".equalsIgnoreCase(p.getCOMPNAME())).findFirst();
        if (clcomponlinecalc2.isPresent()) {
            mat_amtdue = clcomponlinecalc2.get().getAMTDUE();
            mat_amtvodue = clcomponlinecalc2.get().getAMTOVDUE();
        }
        List<BigDecimal> values = Arrays.asList(int_amtdue,int_amtvodue, mat_amtdue, mat_amtvodue);
        result = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return result;
    }

    private static BigDecimal getAMTSETTLCLF(List<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> list) {
        BigDecimal result;
        BigDecimal int_amtdue = BigDecimal.ZERO;
        BigDecimal int_amtvodue = BigDecimal.ZERO;
        BigDecimal mat_amtdue = BigDecimal.ZERO;
        BigDecimal mat_amtvodue = BigDecimal.ZERO;
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> clcomponlinecalc = list.stream()
                .filter(p -> "INT_PENAL".equalsIgnoreCase(p.getCOMPNAME())).findFirst();
        if (clcomponlinecalc.isPresent()) {
            int_amtdue = clcomponlinecalc.get().getAMTLCY();
            int_amtvodue = clcomponlinecalc.get().getAMTOVDUELCY();
        }
        Optional<OnlineCalcFullType.ONLINECALCDET.CLCOMPONLINECALC> clcomponlinecalc2 = list.stream()
                .filter(p -> "MAIN_INT".equalsIgnoreCase(p.getCOMPNAME())).findFirst();
        if (clcomponlinecalc2.isPresent()) {
            mat_amtdue = clcomponlinecalc2.get().getAMTLCY();
            mat_amtvodue = clcomponlinecalc2.get().getAMTOVDUELCY();
        }
        List<BigDecimal> values = Arrays.asList(int_amtdue,int_amtvodue, mat_amtdue, mat_amtvodue);
        result = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return result;
    }
}
