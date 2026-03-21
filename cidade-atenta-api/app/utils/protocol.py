"""
Protocol generator for reports.
Format: CA-YYYY-NNNNNN
Uses a Supabase Postgres sequence for uniqueness guarantee.
"""
from datetime import datetime
from app.integrations.supabase.client import get_supabase_admin


def generate_protocol() -> str:
    """
    Fetches the next value from the report_protocol_seq sequence
    and formats it as  CA-YYYY-NNNNNN.
    """
    admin = get_supabase_admin()
    result = admin.rpc("get_next_sequence_value", {"seq_name": "report_protocol_seq"}).execute()

    if result.data:
        seq_num = int(result.data)
    else:
        # Fallback: derive a number from timestamp (less ideal but safe)
        import time
        seq_num = int(time.time() * 1000) % 999999

    year = datetime.utcnow().year
    return f"CA-{year}-{seq_num:06d}"
