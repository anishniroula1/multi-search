-- Create documents table
CREATE TABLE IF NOT EXISTS documents (
    document_id BIGSERIAL PRIMARY KEY,
    document_type VARCHAR(10) NOT NULL,
    section_name VARCHAR(100) NOT NULL,
    document_size DOUBLE PRECISION,
    content TEXT,
    enrolled_date DATE NOT NULL
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_documents_type ON documents(document_type);
CREATE INDEX IF NOT EXISTS idx_documents_section ON documents(section_name);
CREATE INDEX IF NOT EXISTS idx_documents_enrolled_date ON documents(enrolled_date);
CREATE INDEX IF NOT EXISTS idx_documents_type_section ON documents(document_type, section_name); 