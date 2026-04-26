import streamlit as st
import requests
import pandas as pd

# Configuração da página
st.set_page_config(page_title="Lab Analyzer", layout="wide")
st.title("Lab Analyzer")

# Upload de arquivo
uploaded_file = st.file_uploader("Faça o upload do arquivo de exames", type=["csv"])

if uploaded_file is not None:
    st.write("Arquivo enviado: ", uploaded_file.name)

    # Enviar arquivo para o backend
    with st.spinner("Processando o arquivo..."):
        response = requests.post(
            "http://localhost:8080/api/lab/upload",
            files={"file": uploaded_file.getvalue()}
        )

    if response.status_code == 200:
        # Exibir resultados
        data = response.json()
        df = pd.DataFrame(data)
        st.success("Arquivo processado com sucesso!")
        st.dataframe(df)
    else:
        st.error("Erro ao processar o arquivo. Tente novamente.")