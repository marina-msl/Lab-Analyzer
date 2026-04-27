import streamlit as st
import requests
import pandas as pd
import re

def extract_number(text):
    if not text:
        return None
    text = text.replace(',', '.')
    match = re.search(r'[\d.]+', text)
    try:
        return float(match.group()) if match else None
    except:
        return None

def is_out_of_range(result, reference):
    value = extract_number(result)
    if value is None or not reference:
        return False
    ref = reference.replace(',', '.')
    range_match = re.search(r'([\d.]+)\s*(?:a|-)\s*([\d.]+)', ref)
    if range_match:
        try:
            return value < float(range_match.group(1)) or value > float(range_match.group(2))
        except:
            return False
    upper_match = re.search(r'[Ii]nferior\s+a\s+([\d.]+)', ref)
    if upper_match:
        try:
            return value >= float(upper_match.group(1))
        except:
            return False
    return False

def highlight_row(row):
    if is_out_of_range(row.get('result', ''), row.get('reference', '')):
        return ['', 'color: red; font-weight: bold', '']
    return ['', '', '']

# Configuração da página
st.set_page_config(page_title="Lab Analyzer", layout="wide")
st.markdown("<h1 style='color: #FF1493; text-align: center;'>Lab Analyzer</h1>", unsafe_allow_html=True)

# Upload de arquivo
col1, col2, col3 = st.columns([1, 2, 1])
with col2:
    uploaded_file = st.file_uploader("Faça o upload do arquivo de exames", type=["csv", "pdf"])

if uploaded_file is not None:
    st.write("Arquivo enviado: ", uploaded_file.name)

    # Enviar arquivo para o backend
    with st.spinner("Processando o arquivo..."):
        response = requests.post(
            "http://localhost:8080/api/lab/upload",
            files={"file": (uploaded_file.name, uploaded_file.getvalue())}
        )

    if response.status_code == 200:
        # Exibir resultados
        data = response.json()
        df = pd.DataFrame(data)
        st.success("Arquivo processado com sucesso!")
        st.dataframe(df.style.apply(highlight_row, axis=1))
    else:
        st.error("Erro ao processar o arquivo. Tente novamente.")