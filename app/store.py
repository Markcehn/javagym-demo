"""One shared Store per database URL for the whole Streamlit process."""

import os
from collections.abc import Mapping
from typing import Any

import streamlit as st

from storage import Store, database_url, get_store


@st.cache_resource
def _open(url: str) -> Store:
    return get_store(url)


def app_store() -> Store:
    # Keyed by URL so tests can point DATABASE_URL at a temporary file.
    # st.secrets is passed explicitly: Streamlit Community Cloud copies secrets into
    # os.environ only once st.secrets is first accessed, which after a restart happens
    # after the store is opened, so the first page load would silently use SQLite.
    return _open(database_url(os.environ, _secrets()))


def _secrets() -> Mapping[str, Any]:
    try:
        return dict(st.secrets)
    except FileNotFoundError:  # no secrets.toml at all
        return {}
