import { useState, useRef } from 'react';
import { useTranslation } from 'react-i18next';

interface AddressResult {
  display_name: string;
  lat: string;
  lon: string;
}

interface AddressInputProps {
  value: string;
  onChange: (address: string) => void;
  required?: boolean;
}

export default function AddressInput({ value, onChange, required }: AddressInputProps) {
  const { t } = useTranslation();
  const [inputValue, setInputValue] = useState(value);
  const [suggestions, setSuggestions] = useState<AddressResult[]>([]);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [loading, setLoading] = useState(false);
  const debounceRef = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);

  const searchAddress = async (searchQuery: string) => {
    if (searchQuery.length < 3) {
      setSuggestions([]);
      return;
    }

    setLoading(true);
    try {
      const response = await fetch(
        `https://nominatim.openstreetmap.org/search?format=json&q=${encodeURIComponent(searchQuery)}&limit=5&addressdetails=1`,
        {
          headers: {
            'Accept': 'application/json',
          },
        }
      );
      const data = await response.json();
      setSuggestions(data);
    } catch (error) {
      console.error('Address search error:', error);
      setSuggestions([]);
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const newValue = e.target.value;
    setInputValue(newValue);
    onChange(newValue);

    if (debounceRef.current) {
      window.clearTimeout(debounceRef.current);
    }

    debounceRef.current = window.setTimeout(() => {
      searchAddress(newValue);
    }, 300);
  };

  const handleSelectAddress = (address: AddressResult) => {
    setInputValue(address.display_name);
    onChange(address.display_name);
    setSuggestions([]);
    setShowSuggestions(false);
  };

  return (
    <div className="relative">
      <input
        id="address-input"
        type="text"
        value={inputValue}
        onChange={handleInputChange}
        onFocus={() => setShowSuggestions(true)}
        onBlur={(e) => {
          if (!e.currentTarget.parentElement?.contains(e.relatedTarget as Node)) {
            setTimeout(() => setShowSuggestions(false), 200);
          }
        }}
        required={required}
        placeholder={t('form.locationPlaceholder') || 'Nhập địa chỉ...'}
        className="w-full bg-surface border border-surface-variant rounded-lg px-sm py-sm font-body-sm text-on-surface focus:border-primary focus:ring-1 focus:ring-primary focus:outline-none transition-colors pr-10"
      />
      <div className="absolute right-3 top-1/2 -translate-y-1/2 cursor-pointer"
           onClick={() => document.getElementById('address-input')?.focus()}>
          {loading ? (
            <span className="material-symbols-outlined text-on-surface-variant animate-spin text-[20px]">progress_activity</span>
          ) : (
            <span className="material-symbols-outlined text-on-surface-variant text-[20px]">location_on</span>
          )}
        </div>

      {showSuggestions && suggestions.length > 0 && (
        <div className="absolute z-50 w-full mt-1 bg-surface border border-surface-variant rounded-lg shadow-lg max-h-60 overflow-y-auto"
             onMouseDown={(e) => e.preventDefault()}>
          {suggestions.map((address, index) => (
            <button
              key={index}
              type="button"
              onClick={() => handleSelectAddress(address)}
              className="w-full text-left px-sm py-sm font-body-sm text-on-surface hover:bg-surface-variant transition-colors border-b border-surface-variant/50 last:border-b-0"
            >
              <div className="flex items-start gap-sm">
                <span className="material-symbols-outlined text-primary text-[16px] mt-0.5">place</span>
                <span className="line-clamp-2">{address.display_name}</span>
              </div>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}