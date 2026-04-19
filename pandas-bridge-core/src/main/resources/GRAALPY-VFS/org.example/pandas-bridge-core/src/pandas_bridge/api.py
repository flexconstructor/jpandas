import json
import pandas as pd


def _to_frame(rows_json: str) -> pd.DataFrame:
    rows = json.loads(rows_json)
    return pd.DataFrame(rows)


def _to_json_table(df: pd.DataFrame) -> str:
    payload = {
        "columns": [str(column) for column in df.columns],
        "rows": df.where(pd.notnull(df), None).to_dict(orient="records"),
    }
    return json.dumps(payload)


def from_rows(rows_json: str) -> str:
    return _to_json_table(_to_frame(rows_json))


def select_columns(rows_json: str, columns_json: str) -> str:
    df = _to_frame(rows_json)
    columns = json.loads(columns_json)
    return _to_json_table(df[columns])


def head_rows(rows_json: str, count: int) -> str:
    df = _to_frame(rows_json)
    return _to_json_table(df.head(count))


def filter_equals(rows_json: str, column: str, value_json: str) -> str:
    df = _to_frame(rows_json)
    value = json.loads(value_json)
    if value is None:
        return _to_json_table(df[df[column].isna()])
    return _to_json_table(df[df[column] == value])


def sort_by(rows_json: str, column: str, ascending: bool) -> str:
    df = _to_frame(rows_json)
    return _to_json_table(df.sort_values(by=column, ascending=ascending))


def describe_rows(rows_json: str) -> str:
    df = _to_frame(rows_json)

    numeric_df = df.select_dtypes(include="number")
    numeric_columns = []
    if not numeric_df.empty:
        described_numeric = numeric_df.describe()
        numeric_columns = [
            {
                "column": str(column),
                "count": float(described_numeric.loc["count", column]),
                "mean": float(described_numeric.loc["mean", column]),
                "std": float(described_numeric.loc["std", column]),
                "min": float(described_numeric.loc["min", column]),
                "percentile25": float(described_numeric.loc["25%", column]),
                "percentile50": float(described_numeric.loc["50%", column]),
                "percentile75": float(described_numeric.loc["75%", column]),
                "max": float(described_numeric.loc["max", column]),
            }
            for column in described_numeric.columns
        ]

    categorical_df = df.select_dtypes(exclude="number")
    categorical_columns = []
    if not categorical_df.empty:
        described_categorical = categorical_df.describe()
        categorical_columns = [
            {
                "column": str(column),
                "count": float(described_categorical.loc["count", column]),
                "unique": int(described_categorical.loc["unique", column]),
                "top": None if pd.isna(described_categorical.loc["top", column]) else str(described_categorical.loc["top", column]),
                "frequency": int(described_categorical.loc["freq", column]),
            }
            for column in described_categorical.columns
        ]

    payload = {
        "numericColumns": numeric_columns,
        "categoricalColumns": categorical_columns,
    }
    return json.dumps(payload)


def sum_column(rows_json: str, column: str) -> int:
    df = _to_frame(rows_json)
    return int(df[column].sum())


def mean_column(rows_json: str, column: str) -> float:
    df = _to_frame(rows_json)
    return float(df[column].mean())
