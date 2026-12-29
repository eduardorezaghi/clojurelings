(ns clojurelings.errors1
  (:require [clojure.test :refer [deftest is]]))

(defn parse-int-or [s default-val]
  (try
    (Long/parseLong s)
    (catch NumberFormatException _ default-val)
    (catch NullPointerException _ default-val)))

(defn with-cleanup [cleaned? f]
  (try
    (f)
    (finally
      (reset! cleaned? true))))

(deftest try-catch-finally-test
  (is (= 42 (parse-int-or "42" 0)))
  (is (= -1 (parse-int-or "nope" -1)))
  (is (= 0 (parse-int-or nil 0)))
  (let [cleaned? (atom false)]
    (is (= :done (with-cleanup cleaned? (fn [] :done))))
    (is (true? @cleaned?)))
  (let [cleaned? (atom false)]
    (is (thrown? Exception (with-cleanup cleaned? (fn [] (throw (ex-info "boom" {}))))))
    (is (true? @cleaned?))))
